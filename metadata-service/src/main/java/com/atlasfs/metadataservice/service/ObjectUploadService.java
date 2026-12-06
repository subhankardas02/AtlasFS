package com.atlasfs.metadataservice.service;

import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.atlasfs.metadataservice.client.StorageNodeClient;
import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.ObjectMetadata;

import jakarta.transaction.Transactional;

@Service
public class ObjectUploadService {
    private static final int CHUNK_SIZE = 4 * 1024 * 1024;
    private final StorageNodeClient storageNodeClient;
    private final ObjectMetadataService objectMetadataService;
    private final ObjectChunkService objectChunkService;

    public ObjectUploadService(
            StorageNodeClient storageNodeClient,
            ObjectMetadataService objectMetadataService,
            ObjectChunkService objectChunkService) {

        this.storageNodeClient = storageNodeClient;
        this.objectMetadataService = objectMetadataService;
        this.objectChunkService = objectChunkService;
    }

    @Transactional
    public String uploadObject(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty.");
        }

        byte[] fileData = file.getBytes();

        int totalChunks = (int) Math.ceil(
                (double) fileData.length / CHUNK_SIZE);
        String checksum = objectMetadataService.calculateChecksum(fileData);
        ObjectMetadata metadata = objectMetadataService.createObjectMetadata(
                file.getOriginalFilename(),
                file.getContentType() != null
                        ? file.getContentType()
                        : "application/octet-stream",
                fileData.length,
                checksum,
                totalChunks);
        for (int i = 0; i < totalChunks; i++) {

            int start = i * CHUNK_SIZE;

            int end = Math.min(
                    start + CHUNK_SIZE,
                    fileData.length);

            byte[] chunkData = java.util.Arrays.copyOfRange(
                    fileData, start, end);

            String chunkId = java.util.UUID.randomUUID().toString();

            storageNodeClient.putChunk(chunkId, chunkData);
            objectChunkService.saveChunkMetadata(
                    metadata,
                    chunkId,
                    i,
                    chunkData.length);
        }
        return metadata.getObjectId();
    }

}
