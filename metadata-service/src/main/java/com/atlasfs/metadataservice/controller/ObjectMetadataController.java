package com.atlasfs.metadataservice.controller;

import java.io.IOException;
import org.springframework.http.HttpHeaders;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.atlasfs.metadataservice.model.ObjectMetadata;
import com.atlasfs.metadataservice.service.ObjectDeletionService;
import com.atlasfs.metadataservice.service.ObjectDownloadService;
import com.atlasfs.metadataservice.service.ObjectMetadataService;
import com.atlasfs.metadataservice.service.ObjectUploadService;

@RestController
@RequestMapping("/api/objects")
public class ObjectMetadataController {
    private final ObjectMetadataService objectMetadataService;
    private final ObjectUploadService objectUploadService;
    private final ObjectDownloadService objectDownloadService;
    private final ObjectDeletionService objectDeletionService;

    public ObjectMetadataController(ObjectMetadataService objectMetadataService,
            ObjectUploadService objectUploadService, ObjectDownloadService objectDownloadService,
            ObjectDeletionService objectDeletionService) {
        this.objectMetadataService = objectMetadataService;
        this.objectUploadService = objectUploadService;
        this.objectDownloadService = objectDownloadService;
        this.objectDeletionService = objectDeletionService;
    }

    @GetMapping("/{objectId}")
    public ObjectMetadata getObjectMetadata(@PathVariable String objectId) {

        return objectMetadataService.getObjectMetadata(objectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Object not found"));
    }

    @GetMapping
    public List<ObjectMetadata> getAllObjects() {
        return objectMetadataService.getAllObjects();
    }

    @DeleteMapping("/{objectId}")
    public ResponseEntity<Void> deleteObjectMetadata(@PathVariable String objectId) throws IOException {

        boolean deleted = objectDeletionService.deleteObject(objectId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<String> uploadObject(
            @RequestParam("file") MultipartFile file) throws IOException {

        String objectId = objectUploadService.uploadObject(file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectId);
    }

    @GetMapping("/{objectId}/download")
    public ResponseEntity<byte[]> downloadObject(
            @PathVariable String objectId) throws IOException {

        byte[] fileData = objectDownloadService.downloadObject(objectId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"downloaded-file\"")
                .body(fileData);
    }

}
