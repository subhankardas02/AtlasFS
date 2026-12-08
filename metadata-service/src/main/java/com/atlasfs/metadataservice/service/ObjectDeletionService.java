
package com.atlasfs.metadataservice.service;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.atlasfs.metadataservice.client.StorageNodeClient;
import com.atlasfs.metadataservice.model.ChunkReplica;
import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.ObjectMetadata;

import jakarta.transaction.Transactional;

@Service
public class ObjectDeletionService {

    private final StorageNodeClient storageNodeClient;
    private final ObjectMetadataService objectMetadataService;
    private final ObjectChunkService objectChunkService;
    private final ChunkReplicaService chunkReplicaService;

    public ObjectDeletionService(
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
    public boolean deleteObject(String objectId) throws IOException {

        ObjectMetadata metadata = objectMetadataService
                .getObjectMetadata(objectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Metadata not found"));

        List<ObjectChunk> chunks =
                objectChunkService.getChunksByObjectId(objectId);

        for (ObjectChunk chunk : chunks) {

            List<ChunkReplica> replicas =
                    chunkReplicaService.getReplicas(chunk);

            for (ChunkReplica replica : replicas) {

                storageNodeClient.deleteChunk(
                        replica.getStorageNode(),
                        chunk.getChunkId());
            }
        }

        for (ObjectChunk chunk : chunks) {
            chunkReplicaService.deleteReplicas(chunk);
        }

        objectChunkService.deleteChunksByObjectId(objectId);

        return objectMetadataService.deleteObjectMetadata(objectId);
    }
}
