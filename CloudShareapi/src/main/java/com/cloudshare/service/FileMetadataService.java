package com.cloudshare.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudshare.document.FileMetadataDocument;
import com.cloudshare.document.ProfileDocument;
import com.cloudshare.dto.FileMetadataDTO;
import com.cloudshare.repository.FileMetadataRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileMetadataService {
    private final ProfileService profileService;
    private final UserCreditsService userCreditsService;
    private final FileMetadataRepository fileMetadataRepository;

    public List<FileMetadataDTO> uploadFiles(MultipartFile files[]) {
        ProfileDocument currentProfile = profileService.getCurrentProfile();
        List<FileMetadataDocument> savedFiles = new ArrayList<>();

        if (!userCreditsService.hasEnoughCredits(files.length)) {
            throw new RuntimeException("Not enough credits to upload files. Please purchse more credits");
        }

        Path uploadPath = Paths.get("upload").toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);

            for (MultipartFile file : files) {
                String originalFilename = file.getOriginalFilename();
                String extension = org.springframework.util.StringUtils.getFilenameExtension(originalFilename);
                String fileName = UUID.randomUUID() + (extension == null ? "" : "." + extension);
                Path targetLocation = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

                FileMetadataDocument fileMetadata = FileMetadataDocument.builder()
                        .fileLocation(targetLocation.toString())
                        .name(originalFilename)
                        .size(file.getSize())
                        .type(file.getContentType())
                        .clerkId(currentProfile.getClerkId())
                        .isPublic(false)
                        .uploadedAt(LocalDateTime.now())
                        .build();

                userCreditsService.consumeCredit();

                savedFiles.add(fileMetadataRepository.save(fileMetadata));
            }
        } catch (IOException exception) {
            throw new RuntimeException("Failed to store uploaded files", exception);
        }

        return savedFiles.stream().map(this::mapToDTO)
                .collect(Collectors.toList());

    }

    public List<FileMetadataDTO> getCurrentUserFiles() {
        String clerkId = profileService.getCurrentProfile().getClerkId();
        return fileMetadataRepository.findByClerkId(clerkId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Long countCurrentUserFiles() {
        String clerkId = profileService.getCurrentProfile().getClerkId();
        return fileMetadataRepository.countByClerkId(clerkId);
    }

    private FileMetadataDTO mapToDTO(FileMetadataDocument fileMetadataDocument) {
        return FileMetadataDTO.builder()
                .id(fileMetadataDocument.getId())
                .name(fileMetadataDocument.getName())
                .type(fileMetadataDocument.getType())
                .size(fileMetadataDocument.getSize())
                .clerkId(fileMetadataDocument.getClerkId())
                .isPublic(fileMetadataDocument.getIsPublic())
                .fileLocation(fileMetadataDocument.getFileLocation())
                .uploadedAt(fileMetadataDocument.getUploadedAt())
                .build();
    }

    public List<FileMetadataDTO> getFiles() {
        ProfileDocument currentProfile = profileService.getCurrentProfile();
        List<FileMetadataDocument> files = fileMetadataRepository.findByClerkId(currentProfile.getClerkId());
        return files.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public FileMetadataDTO getPublicFile(String id){
        Optional<FileMetadataDocument> fileOptional = fileMetadataRepository.findById(id);
        if(fileOptional.isEmpty() || !fileOptional.get().getIsPublic()){
            throw new RuntimeException("Unable to get the file");
        }
        FileMetadataDocument document = fileOptional.get();
        return mapToDTO(document);
    }
}
