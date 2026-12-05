package com.atlasfs.metadataservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atlasfs.metadataservice.model.ObjectMetadata;

public interface ObjectMetadataRepository extends JpaRepository<ObjectMetadata, String>{

    boolean existsById(String objectId);
}