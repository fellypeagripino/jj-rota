package com.jjpublicidade.jjrota.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.servlet.MultipartConfigElement;

// RNF06: vídeos de até 50 MB
@Configuration
public class UploadConfig {

    private static final long LIMITE_50_MB = 50L * 1024 * 1024;

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        return new MultipartConfigElement("", LIMITE_50_MB, LIMITE_50_MB, 0);
    }
}