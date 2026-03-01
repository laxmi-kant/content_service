package com.ottnetwork.contentservice.dto;

import com.ottnetwork.common.enums.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Content type is required")
    private ContentType contentType;

    private Integer releaseYear;

    private Integer duration;

    @Size(max = 50, message = "Maturity rating must not exceed 50 characters")
    private String maturityRating;

    @Size(max = 50, message = "Language must not exceed 50 characters")
    private String language;

    private List<UUID> categoryIds;

    private List<String> tagNames;

    private boolean featured;
}
