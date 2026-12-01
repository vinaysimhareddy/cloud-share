package com.cloudshare.controller;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cloudshare.dto.ProfileDTO;
import com.cloudshare.service.ProfileService;
import com.cloudshare.service.UserCreditsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class ClerkWebhookController {

	private static final Logger log = LoggerFactory.getLogger(ClerkWebhookController.class);

	@Value("${clerk.webhook.secret}")
	private String webhookSecret;

	private final ProfileService profileService;
	private final UserCreditsService userCreditsService;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@PostMapping("/clerk")
	public ResponseEntity<?> handleClerkWebhook(
			@RequestHeader(value = "svix-id", required = false) String svixId,
			@RequestHeader(value = "svix-timestamp", required = false) String svixTimestamp,
			@RequestHeader(value = "svix-signature", required = false) String svixSignature,
			@RequestBody String payload) {

		if (svixId == null || svixTimestamp == null || svixSignature == null) {
			log.warn("Clerk Webhook rejected: Missing required Svix headers");
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required Svix headers");
		}

		try {
			boolean isValid = verifyWebhookSignature(svixId, svixTimestamp, svixSignature, payload);
			if (!isValid) {
				log.warn("Clerk Webhook rejected: Invalid signature for svix-id={}", svixId);
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid webhook signature");
			}

			JsonNode rootNode = objectMapper.readTree(payload);
			String eventType = rootNode.path("type").asText("");
			JsonNode data = rootNode.path("data");

			String clerkId = data.path("id").asText("");
			log.info("Processing Clerk Webhook event_type='{}' for clerk_user_id='{}'", eventType, clerkId);

			switch (eventType) {
				case "user.created":
					handleUserCreated(data);
					break;
				case "user.updated":
					handleUserUpdated(data);
					break;
				case "user.deleted":
					handleUserDeleted(data);
					break;
				default:
					log.info("Ignored unhandled Clerk Webhook event_type='{}'", eventType);
					break;
			}

			return ResponseEntity.ok().build();

		} catch (Exception e) {
			log.error("Error processing Clerk Webhook svix-id={}: {}", svixId, e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Webhook processing failed: " + e.getMessage());
		}
	}

	private void handleUserDeleted(JsonNode data) {
		String clerkId = data.path("id").asText("");
		if (!clerkId.isEmpty()) {
			profileService.deleteProfile(clerkId);
			log.info("Successfully deleted user profile for clerk_user_id='{}'", clerkId);
		}
	}

	private void handleUserUpdated(JsonNode data) {
		String clerkId = data.path("id").asText("");
		String email = extractPrimaryEmail(data);
		String firstName = data.path("first_name").asText("");
		String lastName = data.path("last_name").asText("");
		String photoUrl = data.path("image_url").asText("");

		ProfileDTO updatedProfile = ProfileDTO.builder()
				.clerkId(clerkId)
				.email(email)
				.firstName(firstName)
				.lastName(lastName)
				.photoUrl(photoUrl)
				.build();

		ProfileDTO result = profileService.updateProfile(updatedProfile);
		if (result == null) {
			handleUserCreated(data);
		} else {
			log.info("Successfully updated user profile for clerk_user_id='{}'", clerkId);
		}
	}

	private void handleUserCreated(JsonNode data) {
		String clerkId = data.path("id").asText("");
		String email = extractPrimaryEmail(data);
		String firstName = data.path("first_name").asText("");
		String lastName = data.path("last_name").asText("");
		String photoUrl = data.path("image_url").asText("");

		ProfileDTO newProfile = ProfileDTO.builder()
				.clerkId(clerkId)
				.email(email)
				.firstName(firstName)
				.lastName(lastName)
				.photoUrl(photoUrl)
				.build();

		profileService.createProfile(newProfile);
		userCreditsService.createInitialCredits(clerkId);
		log.info("Successfully created user profile & initial credits for clerk_user_id='{}'", clerkId);
	}

	private String extractPrimaryEmail(JsonNode data) {
		String primaryEmailId = data.path("primary_email_address_id").asText("");
		JsonNode emailAddresses = data.path("email_addresses");
		if (emailAddresses.isArray() && emailAddresses.size() > 0) {
			for (JsonNode emailNode : emailAddresses) {
				if (!primaryEmailId.isEmpty() && primaryEmailId.equals(emailNode.path("id").asText())) {
					return emailNode.path("email_address").asText("");
				}
			}
			return emailAddresses.get(0).path("email_address").asText("");
		}
		return "";
	}

	private boolean verifyWebhookSignature(String svixId, String svixTimestamp, String svixSignature, String payload) {
		if (webhookSecret == null || webhookSecret.isBlank()) {
			log.warn("Webhook secret not configured in application properties");
			return false;
		}

		try {
			String secret = webhookSecret;
			if (secret.startsWith("whsec_")) {
				secret = secret.substring(6);
			}
			byte[] secretBytes = Base64.getDecoder().decode(secret);

			String toSign = svixId + "." + svixTimestamp + "." + payload;
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
			byte[] signatureBytes = mac.doFinal(toSign.getBytes(StandardCharsets.UTF_8));
			String expectedSignature = Base64.getEncoder().encodeToString(signatureBytes);

			String[] signatures = svixSignature.split(" ");
			for (String sig : signatures) {
				String[] parts = sig.split(",");
				if (parts.length == 2 && "v1".equals(parts[0])) {
					if (parts[1].equals(expectedSignature)) {
						return true;
					}
				}
			}
		} catch (NoSuchAlgorithmException | InvalidKeyException | IllegalArgumentException e) {
			log.error("Error verifying Svix signature: {}", e.getMessage());
		}
		return false;
	}
}
