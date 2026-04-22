package com.example.board.common.image;

import lombok.Builder;
import java.util.*;

@Builder
public record ImageUploadPolicy (
    long maxFileSize,
    int maxWidth,
    int maxHeight,
    List<String> allowedExtensions,
    double scale,
    float quality
) {
    public static ImageUploadPolicy defaultPolicy() {
        return ImageUploadPolicy.builder()
            .maxFileSize(20 * 1024 * 1024)
            .maxWidth(4000)
            .maxHeight(4000)
            .allowedExtensions(List.of("jpg", "jpeg", "png"))
            .scale(0.5)
            .quality(0.8f)
        .build();
    }
}
