package com.example.board.common.image;

import java.io.IOException;
import java.util.*;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.example.board.common.exceptions.BadRequestException;

@Component
public class ImageChecker {
    public void check(MultipartFile file, ImageUploadPolicy policy) {
        if (file == null) return;
        if (file.getSize() > policy.maxFileSize()) {
            throw new BadRequestException("file", "파일 용량이 제한을 초과했습니다.");
        }
        String originalFileName = file.getOriginalFilename();
        String extension = ((originalFileName != null)? getExtension(originalFileName): "");
        if (!policy.allowedExtensions().contains(extension.toLowerCase()))
            throw new BadRequestException("file", "지원하지 않는 이미지 형식입니다.");
        validateResolution(file, policy);
    }

    private String getExtension(String fileName) {
        if(fileName.isEmpty()) 
            return "";
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
    
    private void validateResolution(MultipartFile file, ImageUploadPolicy policy) {
        try (ImageInputStream iis = ImageIO.createImageInputStream(file.getInputStream())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) throw new BadRequestException("file", "이미지가 유효하지 않습니다.");

            ImageReader reader = readers.next();
            try {
                reader.setInput(iis, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width > policy.maxWidth() || height > policy.maxHeight()) {
                    throw new BadRequestException("file", "해상도가 제한을 초과했습니다.");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new BadRequestException("file", "이미지가 유효하지 않습니다.");
        }
    }
}
