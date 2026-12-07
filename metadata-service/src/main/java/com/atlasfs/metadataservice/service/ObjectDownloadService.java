package com.atlasfs.metadataservice.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.atlasfs.metadataservice.client.StorageNodeClient;
import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.ObjectMetadata;

@Service
public class ObjectDownloadService {
    private final StorageNodeClient storageNodeClient;
    private final ObjectMetadataService objectMetadataService;
    private final ObjectChunkService objectChunkService;

    public ObjectDownloadService(StorageNodeClient storageNodeClient, ObjectMetadataService objectMetadataService,
            ObjectChunkService objectChunkService) {
        this.storageNodeClient = storageNodeClient;
        this.objectMetadataService = objectMetadataService;
        this.objectChunkService = objectChunkService;
    }

    public byte[] downloadObject(String objectId) throws IOException {

        ObjectMetadata objectMetadata = objectMetadataService
                .getObjectMetadata(objectId)
                .orElseThrow(() -> new IllegalArgumentException("Object not found"));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        List<ObjectChunk> chunks = objectChunkService.getChunksByObjectId(objectId);
        for (int i = 0; i < chunks.size(); i++) {
            outputStream.write(storageNodeClient.getChunk(chunks.get(i).getChunkId()));
            
        }
        String checksum = objectMetadataService.calculateChecksum(outputStream.toByteArray());
        if (!checksum.equals(objectMetadata.getChecksum())) {
            throw new IOException("File checksum verification failed.");
        }
        return outputStream.toByteArray();

    }

}
