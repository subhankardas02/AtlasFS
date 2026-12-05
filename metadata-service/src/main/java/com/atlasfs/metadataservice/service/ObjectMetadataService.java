package com.atlasfs.metadataservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.atlasfs.metadataservice.model.ObjectMetadata;
import com.atlasfs.metadataservice.repository.ObjectMetadataRepository;

@Service
public class ObjectMetadataService {

    private final ObjectMetadataRepository objectMetadataRepository;
    private final Validator validator;

    public ObjectMetadataService(ObjectMetadataRepository objectMetadataRepository, Validator validator) {
        this.objectMetadataRepository = objectMetadataRepository;
        this.validator = validator;
    }

    public Optional<ObjectMetadata> getObjectMetadata(String objectId) {
        return objectMetadataRepository.findById(objectId);
    }

    public ObjectMetadata createObjectMetadata(
            String fileName,
            String contentType,
            long size,
            String checksum,
            int totalChunks) {

        ObjectMetadata metadata = new ObjectMetadata();

        metadata.setObjectId(UUID.randomUUID().toString());
        metadata.setFileName(fileName);
        metadata.setContentType(contentType);
        metadata.setSize(size);
        metadata.setChecksum(checksum);
        metadata.setTotalChunks(totalChunks);
        metadata.setCreatedAt(LocalDateTime.now());

        Set<ConstraintViolation<ObjectMetadata>> violations = validator.validate(metadata);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        return objectMetadataRepository.save(metadata);
    }

    public boolean deleteObjectMetadata(String objectId) {

        if (!objectMetadataRepository.existsById(objectId)) {
            return false;
        }

        objectMetadataRepository.deleteById(objectId);
        return true;
    }

    public List<ObjectMetadata> getAllObjects() {
        return objectMetadataRepository.findAll();
    }
}
