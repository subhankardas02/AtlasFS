package com.atlasfs.storagenode.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.atlasfs.storagenode.model.ObjectMetadata;
import com.atlasfs.storagenode.repository.ObjectMetadataRepository;
import com.atlasfs.storagenode.storage.ChunkStorage;

@Service
public class ObjectService {
    private static final int CHUNK_SIZE = 4 * 1024 * 1024;
    private final ChunkStorage chunkStorage;
    private final ObjectMetadataRepository objectMetadataRepository;
    private static final long MAX_OBJECT_SIZE = 1024L * 1024 * 1024;

    public ObjectService(ChunkStorage chunkStorage, ObjectMetadataRepository objectMetadataRepository) {
        this.chunkStorage = chunkStorage;
        this.objectMetadataRepository = objectMetadataRepository;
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
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Filename cannot be empty");
        }
        if (data.length > MAX_OBJECT_SIZE) {
            throw new IllegalArgumentException("File size exceeds 1 GB");
        }
        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }
        ObjectMetadata objectMetadata = new ObjectMetadata();
        objectMetadata.setObjectId(generateObjectId());
        objectMetadata.setFileName(fileName);
        objectMetadata.setSize(data.length);
        objectMetadata.setContentType(contentType);
        objectMetadata.setTotalChunks(calculateTotalChunks(data));
        objectMetadata.setCreatedAt(Instant.now());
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
        objectMetadataRepository.save(objectMetadata);

        return objectMetadata;
    }

    public byte[] getObject(ObjectMetadata metadata) throws IOException {
        byte[] data = new byte[(int) metadata.getSize()];
        for (int i = 0; i < metadata.getTotalChunks(); i++) {

            String chunkId = metadata.getObjectId() + "_chunk_" + i;
            byte[] chunkData = chunkStorage.getChunk(chunkId);
            int destinationPosition = i * CHUNK_SIZE;
            System.arraycopy(chunkData, 0, data, destinationPosition, chunkData.length);
        }
        try {
            String checksum = calculateChecksum(data);
            if (!checksum.equals(metadata.getChecksum())) {
                throw new IOException("Object checksum verification failed");
            }
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Failed to calculate checksum", e);
        }

        return data;
    }

    public Optional<ObjectMetadata> findObjectMetadata(String objectId) {
        return objectMetadataRepository.findById(objectId);
    }

    public void deleteObject(ObjectMetadata metadata) throws IOException {
        for (int i = 0; i < metadata.getTotalChunks(); i++) {
            chunkStorage.deleteChunk(metadata.getObjectId() + "_chunk_" + i);
        }

        objectMetadataRepository.deleteById(metadata.getObjectId());
    }

    public List<ObjectMetadata> getAllObjects() {
        return objectMetadataRepository.findAll();
    }
}
