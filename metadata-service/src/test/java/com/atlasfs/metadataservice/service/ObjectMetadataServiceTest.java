package com.atlasfs.metadataservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import jakarta.validation.Validator;

import com.atlasfs.metadataservice.model.ObjectMetadata;
import com.atlasfs.metadataservice.repository.ObjectMetadataRepository;

public class ObjectMetadataServiceTest {

    @Mock
    private ObjectMetadataRepository repository;

    @Mock
    private Validator validator;

    @InjectMocks
    private ObjectMetadataService objectMetadataService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnObjectMetadataWhenIdExists() {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setObjectId("test-object-123");

        when(repository.findById("test-object-123"))
                .thenReturn(Optional.of(metadata));

        Optional<ObjectMetadata> result = objectMetadataService.getObjectMetadata("test-object-123");

        assertTrue(result.isPresent());
        assertEquals("test-object-123", result.get().getObjectId());

        verify(repository).findById("test-object-123");
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        when(repository.findById("unknown-id"))
                .thenReturn(Optional.empty());

        Optional<ObjectMetadata> result = objectMetadataService.getObjectMetadata("unknown-id");

        assertTrue(result.isEmpty());

        verify(repository).findById("unknown-id");
    }

    @Test
    void shouldDeleteMetadataWhenIdExists() {
        when(repository.existsById("test-object-123"))
                .thenReturn(true);

        boolean result = objectMetadataService.deleteObjectMetadata("test-object-123");

        assertTrue(result);

        verify(repository).existsById("test-object-123");
        verify(repository).deleteById("test-object-123");
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistentId() {
        when(repository.existsById("unknown-id"))
                .thenReturn(false);

        boolean result = objectMetadataService.deleteObjectMetadata("unknown-id");

        assertFalse(result);

        verify(repository).existsById("unknown-id");
        verify(repository, never()).deleteById(anyString());
    }

    @Test
    void shouldCreateAndSaveObjectMetadata() {
        when(repository.save(any(ObjectMetadata.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ObjectMetadata result = objectMetadataService.createObjectMetadata(
                "test.txt",
                "text/plain",
                1024,
                "a".repeat(64),
                1);

        assertNotNull(result.getObjectId());
        assertEquals("test.txt", result.getFileName());
        assertEquals("text/plain", result.getContentType());
        assertEquals(1024, result.getSize());
        assertEquals("a".repeat(64), result.getChecksum());
        assertEquals(1, result.getTotalChunks());
        assertNotNull(result.getCreatedAt());

        verify(repository).save(any(ObjectMetadata.class));
    }
    @Test
void shouldReturnAllObjectMetadata() {
    ObjectMetadata first = new ObjectMetadata();
    first.setObjectId("object-1");

    ObjectMetadata second = new ObjectMetadata();
    second.setObjectId("object-2");

    when(repository.findAll()).thenReturn(List.of(first, second));

    List<ObjectMetadata> result = objectMetadataService.getAllObjects();

    assertEquals(2, result.size());
    assertEquals("object-1", result.get(0).getObjectId());
    assertEquals("object-2", result.get(1).getObjectId());

    verify(repository).findAll();
}

}
