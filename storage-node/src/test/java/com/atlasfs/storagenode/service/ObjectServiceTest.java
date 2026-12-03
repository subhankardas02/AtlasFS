package com.atlasfs.storagenode.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import com.atlasfs.storagenode.model.ObjectMetadata;
import com.atlasfs.storagenode.repository.ObjectMetadataRepository;
import com.atlasfs.storagenode.service.ObjectService;
import com.atlasfs.storagenode.storage.ChunkStorage;

class ObjectServiceTest {

    @TempDir
    Path tempDir;

    private ObjectService objectService;
    private ObjectMetadataRepository repository;

    @BeforeEach
    void setUp() throws IOException {
        ChunkStorage chunkStorage = new ChunkStorage(tempDir);

        repository = Mockito.mock(ObjectMetadataRepository.class);

        objectService = new ObjectService(chunkStorage, repository);
    }

    @Test
    void shouldUploadSmallFile() throws Exception {

        ChunkStorage chunkStorage = new ChunkStorage(tempDir);
        ObjectMetadataRepository repository = Mockito.mock(ObjectMetadataRepository.class);

        ObjectService objectService = new ObjectService(chunkStorage, repository);

        byte[] data = "Hello AtlasFS!".getBytes();

        ObjectMetadata metadata = objectService.createObject(
                data, "hello.txt", "text/plain");
        verify(repository).save(metadata);
        assertNotNull(metadata.getObjectId());
        assertEquals("hello.txt", metadata.getFileName());
        assertEquals(data.length, metadata.getSize());
        assertEquals(1, metadata.getTotalChunks());

        String chunkId = metadata.getObjectId() + "_chunk_0";

        assertTrue(chunkStorage.exists(chunkId));
        assertArrayEquals(data, chunkStorage.getChunk(chunkId));
    }

    @Test
    void shouldSplitLargeFileIntoMultipleChunks() throws Exception {

        ChunkStorage chunkStorage = new ChunkStorage(tempDir);
        ObjectMetadataRepository repository = Mockito.mock(ObjectMetadataRepository.class);

        ObjectService objectService = new ObjectService(chunkStorage, repository);

        byte[] data = new byte[10 * 1024 * 1024];

        ObjectMetadata metadata = objectService.createObject(
                data, "large-file.bin", "application/octet-stream");

        assertEquals(3, metadata.getTotalChunks());

        String objectId = metadata.getObjectId();

        byte[] chunk1 = chunkStorage.getChunk(objectId + "_chunk_0");
        byte[] chunk2 = chunkStorage.getChunk(objectId + "_chunk_1");
        byte[] chunk3 = chunkStorage.getChunk(objectId + "_chunk_2");

        assertEquals(4 * 1024 * 1024, chunk1.length);
        assertEquals(4 * 1024 * 1024, chunk2.length);
        assertEquals(2 * 1024 * 1024, chunk3.length);

        byte[] combined = new byte[data.length];

        System.arraycopy(chunk1, 0, combined, 0, chunk1.length);
        System.arraycopy(chunk2, 0, combined, chunk1.length, chunk2.length);
        System.arraycopy(chunk3, 0, combined, chunk1.length + chunk2.length, chunk3.length);

        assertArrayEquals(data, combined);
    }

    @Test
    void shouldRetrieveOriginalObject() throws Exception {

        ChunkStorage chunkStorage = new ChunkStorage(tempDir);
        ObjectMetadataRepository repository = Mockito.mock(ObjectMetadataRepository.class);

        ObjectService objectService = new ObjectService(chunkStorage, repository);

        byte[] originalData = new byte[10 * 1024 * 1024];

        new java.util.Random(42).nextBytes(originalData);

        ObjectMetadata metadata = objectService.createObject(
                originalData, "test.bin", "application/octet-stream");

        byte[] retrievedData = objectService.getObject(metadata);

        assertArrayEquals(originalData, retrievedData);
    }

    @Test
    void shouldDeleteAllObjectChunks() throws Exception {

        ChunkStorage chunkStorage = new ChunkStorage(tempDir);
        ObjectMetadataRepository repository = Mockito.mock(ObjectMetadataRepository.class);

        ObjectService objectService = new ObjectService(chunkStorage, repository);

        byte[] data = new byte[10 * 1024 * 1024];

        ObjectMetadata metadata = objectService.createObject(
                data, "large-file.bin", "application/octet-stream");

        String objectId = metadata.getObjectId();

        // Verify all three chunks exist
        for (int i = 0; i < 3; i++) {
            String chunkId = objectId + "_chunk_" + i;
            assertTrue(chunkStorage.exists(chunkId));
        }

        // Delete the object
        objectService.deleteObject(metadata);

        // Verify all three chunks are deleted
        for (int i = 0; i < 3; i++) {
            String chunkId = objectId + "_chunk_" + i;
            assertFalse(chunkStorage.exists(chunkId));
        }
    }

    @Test
    void shouldRejectEmptyFile() {
        assertThrows(IllegalArgumentException.class,
                () -> objectService.createObject(new byte[0], "test.txt", "text/plain"));
    }

    @Test
    void shouldRejectMissingFilename() {
        assertThrows(IllegalArgumentException.class, () -> objectService.createObject(
                "Hello AtlasFS".getBytes(),
                " ",
                "text/plain"));
    }

    @Test
    void shouldUseDefaultContentTypeWhenMissing() throws IOException {
        ObjectMetadata metadata = objectService.createObject(
                "Hello AtlasFS".getBytes(),
                "test.bin",
                null);

        assertEquals("application/octet-stream", metadata.getContentType());
    }
}