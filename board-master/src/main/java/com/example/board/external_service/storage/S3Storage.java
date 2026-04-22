package com.example.board.external_service.storage;

import org.springframework.beans.factory.annotation.Value;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@RequiredArgsConstructor
public class S3Storage implements Storage {
    private final S3Client s3Client;
    private final String bucketName;
    private final String tempBucketName;

    @Value("${path.resource-base-url:http://localhost:8080/media-local}")
    private String prodResourceBaseUrl;

    @Override
    public String upload(byte[] data, String path) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(path)
            .contentType("image/jpeg")
        .build();
        PutObjectRequest putTempObjectRequest = PutObjectRequest.builder()
            .bucket(tempBucketName)
            .key(path)
            .contentType("image/jpeg")
        .build();
        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(data));
        s3Client.putObject(putTempObjectRequest, RequestBody.fromBytes(data));
        return String.format("%s/%s", prodResourceBaseUrl, path);
    }
    @Override
    public String getResourceUrl(String key) {
        if (key == null || key.isBlank()) 
            return "";
        
        return String.format("%s/%s", prodResourceBaseUrl, key);
    }
}
