package com.ottnetwork.contentservice.dto;

import com.ottnetwork.common.enums.ContentStatus;
import com.ottnetwork.common.enums.ContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentResponse {

    private UUID id;
    private String title;
    private String slug;
    private String description;
    private ContentType contentType;
    private ContentStatus status;
    private Integer releaseYear;
    private Integer duration;
    private String maturityRating;
    private String language;
    private String thumbnailUrl;
    private String bannerUrl;
    private String trailerUrl;
    private String videoAssetPath;
    private String hlsManifestUrl;
    private Double averageRating;
    private Integer ratingCount;
    private Long viewCount;
    private boolean featured;
    private LocalDateTime publishedAt;
    private UUID createdBy;
    private List<CategoryResponse> categories;
    private List<TagResponse> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
