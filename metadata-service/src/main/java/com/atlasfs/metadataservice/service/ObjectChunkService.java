package com.atlasfs.metadataservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.ObjectMetadata;
import com.atlasfs.metadataservice.repository.ObjectChunkRepository;

import jakarta.transaction.Transactional;

@Service
public class ObjectChunkService {

    private final ObjectChunkRepository objectChunkRepository;

    public ObjectChunkService(ObjectChunkRepository objectChunkRepository) {
        this.objectChunkRepository = objectChunkRepository;
    }

    public ObjectChunk saveChunkMetadata(
            ObjectMetadata objectMetadata,
            String chunkId,
            int chunkIndex,
            long size) {

        ObjectChunk chunk = new ObjectChunk();

        chunk.setObjectMetadata(objectMetadata);
        chunk.setChunkId(chunkId);
        chunk.setChunkIndex(chunkIndex);
        chunk.setSize(size);

        return objectChunkRepository.save(chunk);
    }

    public List<ObjectChunk> getChunksByObjectId(String objectId) {
        return objectChunkRepository
                .findByObjectMetadata_ObjectIdOrderByChunkIndexAsc(objectId);
    }

    @Transactional 
    public void deleteChunksByObjectId(String objectId) {
        objectChunkRepository.deleteByObjectMetadata_ObjectId(objectId);
    }

    
}