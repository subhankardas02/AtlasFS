package com.atlasfs.storagenode.config;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfig {

    @Bean
    public Path storageDirectory(@Value("${atlasfs.storage.directory:data/chunks}") String directory) {
        return Paths.get(directory).toAbsolutePath();
    }
}