
package com.atlasfs.metadataservice.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.atlasfs.metadataservice.client.StorageNodeClient;
import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.ObjectMetadata;
import com.atlasfs.metadataservice.model.StorageNode;

import jakarta.transaction.Transactional;

@Service
public class ObjectUploadService {

    private static final int CHUNK_SIZE = 4 * 1024 * 1024;

    private final StorageNodeClient storageNodeClient;
    private final ObjectMetadataService objectMetadataService;
    private final ObjectChunkService objectChunkService;
    private final NodePlacementService nodePlacementService;
    private final ChunkReplicaService chunkReplicaService;

    public ObjectUploadService(
            StorageNodeClient storageNodeClient,
            ObjectMetadataService objectMetadataService,
            ObjectChunkService objectChunkService,
            NodePlacementService nodePlacementService,
            ChunkReplicaService chunkReplicaService) {

        this.storageNodeClient = storageNodeClient;
        this.objectMetadataService = objectMetadataService;
        this.objectChunkService = objectChunkService;
        this.nodePlacementService = nodePlacementService;
        this.chunkReplicaService = chunkReplicaService;
    }

    @Transactional
    public String uploadObject(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty.");
        }

        byte[] fileData = file.getBytes();

        int totalChunks = (int) Math.ceil(
                (double) fileData.length / CHUNK_SIZE);

        String checksum =
                objectMetadataService.calculateChecksum(fileData);

        ObjectMetadata metadata =
                objectMetadataService.createObjectMetadata(
                        file.getOriginalFilename(),
                        file.getContentType() != null
                                ? file.getContentType()
                                : "application/octet-stream",
                        fileData.length,
                        checksum,
                        totalChunks);

        for (int i = 0; i < totalChunks; i++) {

            int start = i * CHUNK_SIZE;
            int end = Math.min(start + CHUNK_SIZE, fileData.length);

            byte[] chunkData =
                    Arrays.copyOfRange(fileData, start, end);

            String chunkId = UUID.randomUUID().toString();

            List<StorageNode> selectedNodes =
                    nodePlacementService.selectNodes(chunkId);

            List<StorageNode> uploadedNodes = new ArrayList<>();

            try {
                for (StorageNode node : selectedNodes) {
                    storageNodeClient.putChunk(node, chunkId, chunkData);
                    uploadedNodes.add(node);
                }

                ObjectChunk objectChunk =
                        objectChunkService.saveChunkMetadata(
                                metadata,
                                chunkId,
                                i,
                                chunkData.length);

                for (StorageNode node : uploadedNodes) {
                    chunkReplicaService.saveReplica(objectChunk, node);
                }

            } catch (RuntimeException exception) {

                for (StorageNode node : uploadedNodes) {
                    try {
                        storageNodeClient.deleteChunk(node, chunkId);
                    } catch (RuntimeException cleanupException) {
                        exception.addSuppressed(cleanupException);
                    }
                }

                throw exception;
            }
        }

        return metadata.getObjectId();
    }
}
