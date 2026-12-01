package com.atlasfs.storagenode.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.atlasfs.storagenode.model.ObjectMetadata;

public interface ObjectMetadataRepository
        extends JpaRepository<ObjectMetadata, String> {
}