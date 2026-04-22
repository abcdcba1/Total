package com.example.board.common.image;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.example.board.common.exceptions.BadRequestException;
import com.example.board.external_service.storage.Storage;

import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;

@Component
@RequiredArgsConstructor
public class ImageProcessor {
    private final ImageChecker checker;
    private final Storage storage;
    public String process(MultipartFile file, ImageUploadPolicy policy, String key){
        checker.check(file, policy);
        try(ByteArrayOutputStream baos = new ByteArrayOutputStream(1024 * 1024);){
            Thumbnails.of(file.getInputStream())
                .scale(policy.scale())
                .outputQuality(policy.quality())
                .outputFormat("jpg")
                .useExifOrientation(true) // https://exifinfo.org 에서 확인 가능함.
            .toOutputStream(baos);
            byte []binary = baos.toByteArray();
            return storage.upload(binary, key);
        } catch (IOException e) {
            throw new BadRequestException("file", "이미지가 유효하지 않습니다.");
        }
    }
}
