package com.ottnetwork.contentservice.service;

import com.ottnetwork.common.exception.ResourceNotFoundException;
import com.ottnetwork.contentservice.dto.UploadUrlRequest;
import com.ottnetwork.contentservice.dto.UploadUrlResponse;
import com.ottnetwork.contentservice.model.Content;
import com.ottnetwork.contentservice.repository.ContentRepository;
import com.ottnetwork.kafka.KafkaTopics;
import com.ottnetwork.kafka.event.ContentUploadCompletedEvent;
import com.ottnetwork.kafka.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadService {

    private final S3Presigner s3Presigner;
    private final ContentRepository contentRepository;
    private final EventPublisher eventPublisher;

    @Value("${aws.s3.bucket-name:ott-media-assets}")
    private String bucketName;

    @Value("${aws.s3.presigned-url-expiry:3600}")
    private int presignedUrlExpiry;

    public UploadUrlResponse generateUploadUrl(UploadUrlRequest request) {
        log.info("Generating presigned upload URL for file: {}", request.getFileName());

        try {
            String objectKey = "uploads/" + UUID.randomUUID() + "/" + request.getFileName();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(request.getContentType())
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofSeconds(presignedUrlExpiry))
                    .putObjectRequest(putObjectRequest)
                    .build();

            PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);
            String uploadUrl = presignedRequest.url().toString();

            log.info("Presigned URL generated for object key: {}", objectKey);

            return UploadUrlResponse.builder()
                    .uploadUrl(uploadUrl)
                    .objectKey(objectKey)
                    .expiresIn(presignedUrlExpiry)
                    .build();
        } catch (Exception e) {
            log.error("Failed to generate presigned URL: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate presigned upload URL", e);
        }
    }

    @Transactional
    public void confirmUpload(UUID contentId, String objectKey) {
        log.info("Confirming upload for content: {}, objectKey: {}", contentId, objectKey);

        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "id", contentId));

        content.setVideoAssetPath(objectKey);
        contentRepository.save(content);

        ContentUploadCompletedEvent event = ContentUploadCompletedEvent.builder()
                .contentId(content.getId())
                .title(content.getTitle())
                .fileName(objectKey.substring(objectKey.lastIndexOf('/') + 1))
                .storagePath(objectKey)
                .source("content-service")
                .build();
        eventPublisher.publish(KafkaTopics.CONTENT_UPLOAD_COMPLETED, content.getId().toString(), event);

        log.info("Upload confirmed for content: {}", contentId);
    }
}
