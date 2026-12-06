package com.atlasfs.metadataservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atlasfs.metadataservice.model.ObjectChunk;

public interface ObjectChunkRepository
        extends JpaRepository<ObjectChunk, Long> {

    List<ObjectChunk> findByObjectMetadata_ObjectIdOrderByChunkIndexAsc(String objectId);

    void deleteByObjectMetadata_ObjectId(String objectId);
}
