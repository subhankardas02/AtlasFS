
package com.atlasfs.metadataservice.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.atlasfs.metadataservice.client.StorageNodeClient;
import com.atlasfs.metadataservice.model.ChunkReplica;
import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.ObjectMetadata;

import jakarta.transaction.Transactional;

@Service
public class ObjectDownloadService {

    private final StorageNodeClient storageNodeClient;
    private final ObjectMetadataService objectMetadataService;
    private final ObjectChunkService objectChunkService;
    private final ChunkReplicaService chunkReplicaService;

    public ObjectDownloadService(
            StorageNodeClient storageNodeClient,
            ObjectMetadataService objectMetadataService,
            ObjectChunkService objectChunkService,
            ChunkReplicaService chunkReplicaService) {

        this.storageNodeClient = storageNodeClient;
        this.objectMetadataService = objectMetadataService;
        this.objectChunkService = objectChunkService;
        this.chunkReplicaService = chunkReplicaService;
    }

    @Transactional
    public byte[] downloadObject(String objectId) throws IOException {

        ObjectMetadata metadata = objectMetadataService
                .getObjectMetadata(objectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Object not found"));

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        List<ObjectChunk> chunks =
                objectChunkService.getChunksByObjectId(objectId);

        for (ObjectChunk chunk : chunks) {

            List<ChunkReplica> replicas =
                    chunkReplicaService.getReplicas(chunk);

            if (replicas.isEmpty()) {
                throw new IOException(
                        "No replicas found for chunk: " + chunk.getChunkId());
            }

            byte[] chunkData = null;

            for (ChunkReplica replica : replicas) {

                try {
                    chunkData = storageNodeClient.getChunk(
                            replica.getStorageNode(),
                            chunk.getChunkId());

                    break;

                } catch (RuntimeException exception) {
    
                }
            }

            if (chunkData == null) {
                throw new IOException(
                        "All replicas are unavailable for chunk: "
                                + chunk.getChunkId());
            }

            outputStream.write(chunkData);
        }

        byte[] fileData = outputStream.toByteArray();

        String checksum =
                objectMetadataService.calculateChecksum(fileData);

        if (!checksum.equals(metadata.getChecksum())) {
            throw new IOException(
                    "File checksum verification failed.");
        }

        return fileData;
    }
}
