package com.atlasfs.storagenode.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.atlasfs.storagenode.model.ObjectMetadata;
import com.atlasfs.storagenode.storage.ChunkStorage;

@Service
public class ObjectService {
    private static final int CHUNK_SIZE = 4 * 1024 * 1024;
    private final ChunkStorage chunkStorage;

    public ObjectService(ChunkStorage chunkStorage) {
        this.chunkStorage = chunkStorage;
    }

    private String generateObjectId() {
        return UUID.randomUUID().toString();
    }

    private int calculateTotalChunks(byte[] data) {
        return (data.length + CHUNK_SIZE - 1) / CHUNK_SIZE;
    }

    private String calculateChecksum(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);

        return HexFormat.of().formatHex(hash);
    }

    public ObjectMetadata createObject(byte[] data, String fileName, String contentType) throws IOException {
        ObjectMetadata objectMetadata = new ObjectMetadata();
        objectMetadata.setObjectId(generateObjectId());
        objectMetadata.setFileName(fileName);
        objectMetadata.setSize(data.length);
        objectMetadata.setContentType(contentType);
        objectMetadata.setTotalChunks(calculateTotalChunks(data));
        try {
            objectMetadata.setChecksum(calculateChecksum(data));
        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate checksum ", e);
        }
        for (int i = 0; i < objectMetadata.getTotalChunks(); i++) {

            int start = i * CHUNK_SIZE;
            int end = Math.min(start + CHUNK_SIZE, data.length);

            byte[] chunkData = Arrays.copyOfRange(data, start, end);

            String chunkId = objectMetadata.getObjectId() + "_chunk_" + i;

            chunkStorage.putChunk(chunkId, chunkData);
        }

        return objectMetadata;
    }

}
