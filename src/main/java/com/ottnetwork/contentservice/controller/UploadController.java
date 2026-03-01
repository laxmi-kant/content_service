package com.ottnetwork.contentservice.controller;

import com.ottnetwork.common.dto.ApiResponse;
import com.ottnetwork.contentservice.dto.UploadUrlRequest;
import com.ottnetwork.contentservice.dto.UploadUrlResponse;
import com.ottnetwork.contentservice.service.UploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/content/upload")
@RequiredArgsConstructor
@Tag(name = "Upload", description = "Content upload management endpoints")
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/presigned-url")
    @Operation(summary = "Generate a presigned URL for direct file upload to S3")
    public ResponseEntity<ApiResponse<UploadUrlResponse>> generateUploadUrl(
            @Valid @RequestBody UploadUrlRequest request) {
        UploadUrlResponse response = uploadService.generateUploadUrl(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Presigned URL generated successfully"));
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirm a completed upload and associate it with content")
    public ResponseEntity<ApiResponse<Void>> confirmUpload(
            @RequestParam UUID contentId,
            @RequestParam String objectKey) {
        uploadService.confirmUpload(contentId, objectKey);
        return ResponseEntity.ok(ApiResponse.success(null, "Upload confirmed successfully"));
    }
}
