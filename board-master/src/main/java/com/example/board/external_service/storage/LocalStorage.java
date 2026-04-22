package com.example.board.external_service.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;

import com.example.board.common.exceptions.BadRequestException;

public class LocalStorage implements Storage {
    @Value("${path.resource-base-path:media-local}")
    private String localResourceBasePath;

    @Value("${path.resource-base-url:http://localhost:8080/media-local}")
    private String localResourceBaseUrl;
    
    @Override
    public String upload(byte[] data, String path) {
        try {
            Path targetPath = Paths.get(localResourceBasePath).resolve(path).toAbsolutePath().normalize();
            if (targetPath.getParent() != null && !Files.exists(targetPath.getParent())) {
                Files.createDirectories(targetPath.getParent());
            }
            Files.write(targetPath, data);
            return String.format("%s/%s", localResourceBaseUrl, path);
        } catch (IOException e) {
            throw new BadRequestException("file", "이미지를 업로드 할 수 없습니다.");
        }
    }

    @Override
    public String getResourceUrl(String key) {
        if (key == null || key.isBlank()) 
            return "";
        
        return String.format("%s/%s", localResourceBaseUrl, key);
    }
}
