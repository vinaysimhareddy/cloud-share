package com.cloudshare.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.cloudshare.document.ProfileDocument;
import com.cloudshare.dto.ProfileDTO;
import com.cloudshare.repository.ProfileRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileService {

	private final ProfileRepository profileRepository;

	public ProfileDTO createProfile(ProfileDTO profileDTO) {
		// 1. Check if profile exists by Clerk ID
		if (profileRepository.existsByClerkId(profileDTO.getClerkId())) {
			return updateProfile(profileDTO);
		}

		// 2. Check if profile exists by Email to prevent DuplicateKeyException
		if (profileDTO.getEmail() != null && !profileDTO.getEmail().isEmpty()) {
			Optional<ProfileDocument> existingByEmail = profileRepository.findByEmail(profileDTO.getEmail());
			if (existingByEmail.isPresent()) {
				ProfileDocument existingProfile = existingByEmail.get();
				existingProfile.setClerkId(profileDTO.getClerkId());
				if (profileDTO.getFirstName() != null && !profileDTO.getFirstName().isEmpty()) {
					existingProfile.setFirstName(profileDTO.getFirstName());
				}
				if (profileDTO.getLastName() != null && !profileDTO.getLastName().isEmpty()) {
					existingProfile.setLastName(profileDTO.getLastName());
				}
				if (profileDTO.getPhotoUrl() != null && !profileDTO.getPhotoUrl().isEmpty()) {
					existingProfile.setPhotoUrl(profileDTO.getPhotoUrl());
				}
				existingProfile = profileRepository.save(existingProfile);
				return mapToDTO(existingProfile);
			}
		}

		// 3. Create new profile
		ProfileDocument profile = ProfileDocument.builder()
				.clerkId(profileDTO.getClerkId())
				.email(profileDTO.getEmail())
				.firstName(profileDTO.getFirstName())
				.lastName(profileDTO.getLastName())
				.photoUrl(profileDTO.getPhotoUrl())
				.credits(5)
				.createdAt(Instant.now())
				.build();

		try {
			profile = profileRepository.save(profile);
		} catch (DuplicateKeyException e) {
			// Fallback: lookup by clerkId or email and update
			ProfileDocument existing = profileRepository.findByClerkId(profileDTO.getClerkId());
			if (existing == null && profileDTO.getEmail() != null) {
				existing = profileRepository.findByEmail(profileDTO.getEmail()).orElse(null);
			}
			if (existing != null) {
				existing.setClerkId(profileDTO.getClerkId());
				existing.setEmail(profileDTO.getEmail());
				profile = profileRepository.save(existing);
			} else {
				throw e;
			}
		}

		return mapToDTO(profile);
	}

	public ProfileDTO updateProfile(ProfileDTO profileDTO) {
		ProfileDocument existingProfile = profileRepository.findByClerkId(profileDTO.getClerkId());
		if (existingProfile == null && profileDTO.getEmail() != null && !profileDTO.getEmail().isEmpty()) {
			existingProfile = profileRepository.findByEmail(profileDTO.getEmail()).orElse(null);
		}

		if (existingProfile != null) {
			if (profileDTO.getClerkId() != null && !profileDTO.getClerkId().isEmpty()) {
				existingProfile.setClerkId(profileDTO.getClerkId());
			}
			if (profileDTO.getEmail() != null && !profileDTO.getEmail().isEmpty()) {
				existingProfile.setEmail(profileDTO.getEmail());
			}
			if (profileDTO.getFirstName() != null && !profileDTO.getFirstName().isEmpty()) {
				existingProfile.setFirstName(profileDTO.getFirstName());
			}
			if (profileDTO.getLastName() != null && !profileDTO.getLastName().isEmpty()) {
				existingProfile.setLastName(profileDTO.getLastName());
			}
			if (profileDTO.getPhotoUrl() != null && !profileDTO.getPhotoUrl().isEmpty()) {
				existingProfile.setPhotoUrl(profileDTO.getPhotoUrl());
			}
			existingProfile = profileRepository.save(existingProfile);
			return mapToDTO(existingProfile);
		}
		return null;
	}

	public boolean existsByClerkId(String clerkId) {
		return profileRepository.existsByClerkId(clerkId);
	}

	public void deleteProfile(String clerkId) {
		ProfileDocument existingProfile = profileRepository.findByClerkId(clerkId);
		if (existingProfile != null) {
			profileRepository.delete(existingProfile);
		}
	}

	private ProfileDTO mapToDTO(ProfileDocument profile) {
		return ProfileDTO.builder()
				.id(profile.getId())
				.clerkId(profile.getClerkId())
				.email(profile.getEmail())
				.firstName(profile.getFirstName())
				.lastName(profile.getLastName())
				.photoUrl(profile.getPhotoUrl())
				.credits(profile.getCredits())
				.createdAt(profile.getCreatedAt())
				.build();
	}

	public ProfileDocument getCurrentProfile() {
		if (SecurityContextHolder.getContext().getAuthentication() == null) {
			throw new UsernameNotFoundException("User not authenticated");
		}
		String clerkId = SecurityContextHolder.getContext().getAuthentication().getName();
		return profileRepository.findByClerkId(clerkId);
	}
}
