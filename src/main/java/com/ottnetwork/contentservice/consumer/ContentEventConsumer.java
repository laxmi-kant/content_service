package com.ottnetwork.contentservice.consumer;

import com.ottnetwork.common.enums.ContentStatus;
import com.ottnetwork.common.exception.ResourceNotFoundException;
import com.ottnetwork.contentservice.model.Content;
import com.ottnetwork.contentservice.repository.ContentRepository;
import com.ottnetwork.contentservice.service.ContentService;
import com.ottnetwork.kafka.KafkaTopics;
import com.ottnetwork.kafka.event.ContentRatedEvent;
import com.ottnetwork.kafka.event.TranscodeCompletedEvent;
import com.ottnetwork.kafka.event.TranscodeFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContentEventConsumer {

    private final ContentRepository contentRepository;
    private final ContentService contentService;

    @KafkaListener(
            topics = KafkaTopics.TRANSCODE_COMPLETED,
            groupId = "content-service-transcode-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void handleTranscodeCompleted(TranscodeCompletedEvent event) {
        log.info("Received transcode completed event for content: {}, job: {}",
                event.getContentId(), event.getJobId());

        try {
            Content content = contentRepository.findById(event.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Content", "id", event.getContentId()));

            content.setHlsManifestUrl(event.getOutputPath());

            if (content.getStatus() == ContentStatus.PROCESSING) {
                content.setStatus(ContentStatus.PUBLISHED);
                log.info("Content {} status changed from PROCESSING to PUBLISHED", event.getContentId());
            }

            contentRepository.save(content);
            log.info("Content {} updated with HLS manifest URL: {}", event.getContentId(), event.getOutputPath());
        } catch (Exception e) {
            log.error("Failed to handle transcode completed event for content: {}", event.getContentId(), e);
        }
    }

    @KafkaListener(
            topics = KafkaTopics.TRANSCODE_FAILED,
            groupId = "content-service-transcode-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void handleTranscodeFailed(TranscodeFailedEvent event) {
        log.error("Received transcode failed event for content: {}, job: {}, error: {}",
                event.getContentId(), event.getJobId(), event.getErrorMessage());

        try {
            Content content = contentRepository.findById(event.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Content", "id", event.getContentId()));

            content.setStatus(ContentStatus.DRAFT);
            contentRepository.save(content);

            log.info("Content {} status reverted to DRAFT due to transcode failure", event.getContentId());
        } catch (Exception e) {
            log.error("Failed to handle transcode failed event for content: {}", event.getContentId(), e);
        }
    }

    @KafkaListener(
            topics = KafkaTopics.SOCIAL_RATING_ADDED,
            groupId = "content-service-rating-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleContentRated(ContentRatedEvent event) {
        log.info("Received content rated event for content: {}, rating: {}, by user: {}",
                event.getContentId(), event.getRating(), event.getUserId());

        try {
            Content content = contentRepository.findById(event.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Content", "id", event.getContentId()));

            // Recalculate average rating
            int currentCount = content.getRatingCount() != null ? content.getRatingCount() : 0;
            double currentAvg = content.getAverageRating() != null ? content.getAverageRating() : 0.0;

            int newCount = currentCount + 1;
            double newAvg = ((currentAvg * currentCount) + event.getRating()) / newCount;

            contentService.updateContentRating(event.getContentId(), newAvg, newCount);

            log.info("Content {} rating updated - newAvg: {}, newCount: {}", event.getContentId(), newAvg, newCount);
        } catch (Exception e) {
            log.error("Failed to handle content rated event for content: {}", event.getContentId(), e);
        }
    }
}
