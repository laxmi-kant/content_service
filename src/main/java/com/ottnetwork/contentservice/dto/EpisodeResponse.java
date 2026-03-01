package com.ottnetwork.contentservice.dto;

import com.ottnetwork.common.enums.ContentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EpisodeResponse {

    private UUID id;
    private UUID seasonId;
    private Integer episodeNumber;
    private String title;
    private String description;
    private Integer duration;
    private String thumbnailUrl;
    private String videoAssetPath;
    private String hlsManifestUrl;
    private ContentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
