package com.atlasfs.metadataservice.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.atlasfs.metadataservice.model.ObjectMetadata;
import com.atlasfs.metadataservice.service.ObjectMetadataService;

@RestController
@RequestMapping("/api/objects")
public class ObjectMetadataController {
    private final ObjectMetadataService objectMetadataService;

    public ObjectMetadataController(ObjectMetadataService objectMetadataService) {
        this.objectMetadataService = objectMetadataService;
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
    public ResponseEntity<Void> deleteObjectMetadata(@PathVariable String objectId) {

        boolean deleted = objectMetadataService.deleteObjectMetadata(objectId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

}
