package com.atlasfs.metadataservice.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Set;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;

import com.atlasfs.metadataservice.model.ObjectMetadata;

public class ObjectMetadataValidationTest {

    @Test
    void shouldRejectInvalidChecksum() {

        Validator validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();

        ObjectMetadata metadata = new ObjectMetadata();

        metadata.setObjectId("object-123");
        metadata.setFileName("test.txt");
        metadata.setContentType("text/plain");
        metadata.setSize(100);
        metadata.setChecksum("invalid-checksum");
        metadata.setTotalChunks(1);
        metadata.setCreatedAt(LocalDateTime.now());

        Set<ConstraintViolation<ObjectMetadata>> violations = validator.validate(metadata);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldAcceptValidMetadata() {

        Validator validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();

        ObjectMetadata metadata = new ObjectMetadata();

        metadata.setObjectId("object-123");
        metadata.setFileName("test.txt");
        metadata.setContentType("text/plain");
        metadata.setSize(100);
        metadata.setChecksum("a".repeat(64));
        metadata.setTotalChunks(1);
        metadata.setCreatedAt(LocalDateTime.now());

        Set<ConstraintViolation<ObjectMetadata>> violations = validator.validate(metadata);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectBlankFileName() {

        Validator validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();

        ObjectMetadata metadata = new ObjectMetadata();

        metadata.setObjectId("object-123");
        metadata.setFileName(" ");
        metadata.setContentType("text/plain");
        metadata.setSize(100);
        metadata.setChecksum("a".repeat(64));
        metadata.setTotalChunks(1);
        metadata.setCreatedAt(LocalDateTime.now());

        Set<ConstraintViolation<ObjectMetadata>> violations = validator.validate(metadata);

        assertFalse(violations.isEmpty());
    }

}
