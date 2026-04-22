package com.example.board.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.example.board.external_service.storage.*;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class StorageConfig {
    @Value("${spring.cloud.aws.credentials.access-key:}")
    private String accessKey;

    @Value("${spring.cloud.aws.credentials.secret-key:}")
    private String secretKey;

    @Value("${spring.cloud.aws.region.static:}")
    private String region;

    @Value("${spring.cloud.aws.s3.bucket:}")
    private String bucketName;

    @Value("${spring.cloud.aws.s3.temp-bucket:}")
    private String tempBucketName;

    @Bean
    @Profile("!prod")
    public Storage localStorage() {
        return new LocalStorage();
    }

    @Bean
    @Profile("prod")
    public Storage s3Storage() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        S3Client s3Client = S3Client.builder()
            .region(Region.of(region))
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
        .build();
        
        return new S3Storage(s3Client, bucketName, tempBucketName);
    }
}
