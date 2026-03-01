package com.ottnetwork.contentservice.service;

import com.ottnetwork.common.dto.PagedResponse;
import com.ottnetwork.common.enums.ContentStatus;
import com.ottnetwork.common.exception.ResourceNotFoundException;
import com.ottnetwork.common.util.SlugUtils;
import com.ottnetwork.contentservice.dto.ContentRequest;
import com.ottnetwork.contentservice.dto.ContentResponse;
import com.ottnetwork.contentservice.mapper.ContentMapper;
import com.ottnetwork.contentservice.model.Category;
import com.ottnetwork.contentservice.model.Content;
import com.ottnetwork.contentservice.model.Tag;
import com.ottnetwork.contentservice.repository.CategoryRepository;
import com.ottnetwork.contentservice.repository.ContentRepository;
import com.ottnetwork.contentservice.repository.TagRepository;
import com.ottnetwork.kafka.KafkaTopics;
import com.ottnetwork.kafka.event.ContentPublishedEvent;
import com.ottnetwork.kafka.event.ContentUpdatedEvent;
import com.ottnetwork.kafka.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ContentService {

    private final ContentRepository contentRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ContentMapper contentMapper;
    private final EventPublisher eventPublisher;

    public ContentResponse createContent(ContentRequest request, UUID createdBy) {
        log.info("Creating content: {} by user: {}", request.getTitle(), createdBy);

        Content content = Content.builder()
                .title(request.getTitle())
                .slug(SlugUtils.toSlug(request.getTitle()))
                .description(request.getDescription())
                .contentType(request.getContentType())
                .status(ContentStatus.DRAFT)
                .releaseYear(request.getReleaseYear())
                .duration(request.getDuration())
                .maturityRating(request.getMaturityRating())
                .language(request.getLanguage())
                .featured(request.isFeatured())
                .averageRating(0.0)
                .ratingCount(0)
                .viewCount(0L)
                .createdBy(createdBy)
                .build();

        // Resolve categories
        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            Set<Category> categories = new HashSet<>(categoryRepository.findAllById(request.getCategoryIds()));
            content.setCategories(categories);
        }

        // Resolve or create tags
        if (request.getTagNames() != null && !request.getTagNames().isEmpty()) {
            Set<Tag> tags = resolveOrCreateTags(request.getTagNames());
            content.setTags(tags);
        }

        Content saved = contentRepository.save(content);
        log.info("Content created with id: {}", saved.getId());
        return contentMapper.toContentResponse(saved);
    }

    public ContentResponse updateContent(UUID id, ContentRequest request) {
        log.info("Updating content: {}", id);

        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "id", id));

        content.setTitle(request.getTitle());
        content.setSlug(SlugUtils.toSlug(request.getTitle()));
        content.setDescription(request.getDescription());
        content.setContentType(request.getContentType());
        content.setReleaseYear(request.getReleaseYear());
        content.setDuration(request.getDuration());
        content.setMaturityRating(request.getMaturityRating());
        content.setLanguage(request.getLanguage());
        content.setFeatured(request.isFeatured());

        // Update categories
        if (request.getCategoryIds() != null) {
            Set<Category> categories = new HashSet<>(categoryRepository.findAllById(request.getCategoryIds()));
            content.setCategories(categories);
        }

        // Update tags
        if (request.getTagNames() != null) {
            Set<Tag> tags = resolveOrCreateTags(request.getTagNames());
            content.setTags(tags);
        }

        Content saved = contentRepository.save(content);

        // Publish content updated event
        ContentUpdatedEvent event = ContentUpdatedEvent.builder()
                .contentId(saved.getId())
                .title(saved.getTitle())
                .description(saved.getDescription())
                .contentType(saved.getContentType() != null ? saved.getContentType().name() : null)
                .categories(saved.getCategories().stream()
                        .map(Category::getName)
                        .collect(Collectors.toList()))
                .tags(saved.getTags().stream()
                        .map(Tag::getName)
                        .collect(Collectors.toList()))
                .source("content-service")
                .build();
        eventPublisher.publish(KafkaTopics.CONTENT_UPDATED, saved.getId().toString(), event);

        log.info("Content updated: {}", saved.getId());
        return contentMapper.toContentResponse(saved);
    }

    @Transactional(readOnly = true)
    public ContentResponse getContent(UUID id) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "id", id));
        return contentMapper.toContentResponse(content);
    }

    @Transactional(readOnly = true)
    public ContentResponse getContentBySlug(String slug) {
        Content content = contentRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "slug", slug));
        return contentMapper.toContentResponse(content);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ContentResponse> listContents(Pageable pageable, ContentStatus status) {
        Page<Content> page;
        if (status != null) {
            page = contentRepository.findByStatus(status, pageable);
        } else {
            page = contentRepository.findAll(pageable);
        }
        return buildPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ContentResponse> searchContents(String query, Pageable pageable) {
        Page<Content> page = contentRepository.searchByTitle(query, pageable);
        return buildPagedResponse(page);
    }

    public ContentResponse publishContent(UUID id) {
        log.info("Publishing content: {}", id);

        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "id", id));

        content.setStatus(ContentStatus.PUBLISHED);
        content.setPublishedAt(LocalDateTime.now());
        Content saved = contentRepository.save(content);

        // Publish content published event
        ContentPublishedEvent event = ContentPublishedEvent.builder()
                .contentId(saved.getId())
                .title(saved.getTitle())
                .description(saved.getDescription())
                .contentType(saved.getContentType() != null ? saved.getContentType().name() : null)
                .categories(saved.getCategories().stream()
                        .map(Category::getName)
                        .collect(Collectors.toList()))
                .tags(saved.getTags().stream()
                        .map(Tag::getName)
                        .collect(Collectors.toList()))
                .source("content-service")
                .build();
        eventPublisher.publish(KafkaTopics.CONTENT_PUBLISHED, saved.getId().toString(), event);

        log.info("Content published: {}", saved.getId());
        return contentMapper.toContentResponse(saved);
    }

    public ContentResponse unpublishContent(UUID id) {
        log.info("Unpublishing content: {}", id);

        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "id", id));

        content.setStatus(ContentStatus.UNPUBLISHED);
        Content saved = contentRepository.save(content);

        log.info("Content unpublished: {}", saved.getId());
        return contentMapper.toContentResponse(saved);
    }

    public void deleteContent(UUID id) {
        log.info("Deleting content: {}", id);

        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "id", id));

        contentRepository.delete(content);
        log.info("Content deleted: {}", id);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ContentResponse> getContentsByCategory(UUID categoryId, Pageable pageable) {
        Page<Content> page = contentRepository.findByCategoriesId(categoryId, pageable);
        return buildPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public List<ContentResponse> getFeaturedContent() {
        List<Content> featured = contentRepository.findByFeaturedTrue();
        return contentMapper.toContentResponseList(featured);
    }

    public void updateContentRating(UUID contentId, double avgRating, int count) {
        log.info("Updating rating for content: {} - avgRating: {}, count: {}", contentId, avgRating, count);

        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content", "id", contentId));

        content.setAverageRating(avgRating);
        content.setRatingCount(count);
        contentRepository.save(content);

        log.info("Content rating updated: {}", contentId);
    }

    // ---- Helper methods ----

    private Set<Tag> resolveOrCreateTags(List<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        for (String tagName : tagNames) {
            Tag tag = tagRepository.findByNameIgnoreCase(tagName.trim())
                    .orElseGet(() -> {
                        Tag newTag = Tag.builder()
                                .name(tagName.trim())
                                .slug(SlugUtils.toSlug(tagName.trim()))
                                .build();
                        return tagRepository.save(newTag);
                    });
            tags.add(tag);
        }
        return tags;
    }

    private PagedResponse<ContentResponse> buildPagedResponse(Page<Content> page) {
        List<ContentResponse> content = page.getContent().stream()
                .map(contentMapper::toContentResponse)
                .collect(Collectors.toList());

        return PagedResponse.<ContentResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
