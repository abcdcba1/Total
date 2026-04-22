package com.example.board.config;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

@Configuration
@Profile("!prod")
public class LocalMediaWebConfig implements WebMvcConfigurer {
    @Value("${path.resource-base-path:media-local}")
    private String localPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = Paths.get(localPath).toAbsolutePath().toString();
        String pathPattern = String.format("/%s/**", localPath);
        registry.addResourceHandler(pathPattern)
                .addResourceLocations("file:" + absolutePath + "/");
    }
}