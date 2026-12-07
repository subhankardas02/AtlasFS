package com.atlasfs.metadataservice.service;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.atlasfs.metadataservice.client.StorageNodeClient;
import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.ObjectMetadata;

@Service
public class ObjectDeletionService {
    private final StorageNodeClient storageNodeClient;
    private final ObjectMetadataService objectMetadataService;
    private final ObjectChunkService objectChunkService;

    public ObjectDeletionService(StorageNodeClient storageNodeClient, ObjectMetadataService objectMetadataService,
            ObjectChunkService objectChunkService) {
        this.storageNodeClient = storageNodeClient;
        this.objectMetadataService = objectMetadataService;
        this.objectChunkService = objectChunkService;
    }

    public boolean deleteObject(String objectId) throws IOException{
        ObjectMetadata objectMetadata=objectMetadataService.getObjectMetadata(objectId)
                .orElseThrow(() -> new IllegalArgumentException("Metadata not found"));

        List<ObjectChunk> chunks=objectChunkService.getChunksByObjectId(objectId);
        
        for(int i=0; i<chunks.size(); i++){
            storageNodeClient.deleteChunk(chunks.get(i).getChunkId());
        }
        objectChunkService.deleteChunksByObjectId(objectId);
        return objectMetadataService.deleteObjectMetadata(objectId);
    }

}
