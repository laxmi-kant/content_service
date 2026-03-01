package com.ottnetwork.contentservice.controller;

import com.ottnetwork.common.dto.ApiResponse;
import com.ottnetwork.common.dto.PagedResponse;
import com.ottnetwork.common.enums.ContentStatus;
import com.ottnetwork.contentservice.dto.ContentRequest;
import com.ottnetwork.contentservice.dto.ContentResponse;
import com.ottnetwork.contentservice.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/content")
@RequiredArgsConstructor
@Tag(name = "Content", description = "Content management endpoints")
public class ContentController {

    private final ContentService contentService;

    @PostMapping
    @Operation(summary = "Create new content")
    public ResponseEntity<ApiResponse<ContentResponse>> createContent(
            @Valid @RequestBody ContentRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID createdBy) {
        ContentResponse response = contentService.createContent(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Content created successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update existing content")
    public ResponseEntity<ApiResponse<ContentResponse>> updateContent(
            @PathVariable UUID id,
            @Valid @RequestBody ContentRequest request) {
        ContentResponse response = contentService.updateContent(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Content updated successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get content by ID")
    public ResponseEntity<ApiResponse<ContentResponse>> getContent(@PathVariable UUID id) {
        ContentResponse response = contentService.getContent(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get content by slug")
    public ResponseEntity<ApiResponse<ContentResponse>> getContentBySlug(@PathVariable String slug) {
        ContentResponse response = contentService.getContentBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "List all content with optional status filter")
    public ResponseEntity<ApiResponse<PagedResponse<ContentResponse>>> listContents(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) ContentStatus status) {
        PagedResponse<ContentResponse> response = contentService.listContents(pageable, status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search content by title")
    public ResponseEntity<ApiResponse<PagedResponse<ContentResponse>>> searchContents(
            @RequestParam("q") String query,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<ContentResponse> response = contentService.searchContents(query, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Publish content")
    public ResponseEntity<ApiResponse<ContentResponse>> publishContent(@PathVariable UUID id) {
        ContentResponse response = contentService.publishContent(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Content published successfully"));
    }

    @PostMapping("/{id}/unpublish")
    @Operation(summary = "Unpublish content")
    public ResponseEntity<ApiResponse<ContentResponse>> unpublishContent(@PathVariable UUID id) {
        ContentResponse response = contentService.unpublishContent(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Content unpublished successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete content")
    public ResponseEntity<ApiResponse<Void>> deleteContent(@PathVariable UUID id) {
        contentService.deleteContent(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Content deleted successfully"));
    }

    @GetMapping("/featured")
    @Operation(summary = "Get featured content")
    public ResponseEntity<ApiResponse<List<ContentResponse>>> getFeaturedContent() {
        List<ContentResponse> response = contentService.getFeaturedContent();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get content by category")
    public ResponseEntity<ApiResponse<PagedResponse<ContentResponse>>> getContentsByCategory(
            @PathVariable UUID categoryId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<ContentResponse> response = contentService.getContentsByCategory(categoryId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
