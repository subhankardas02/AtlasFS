package com.atlasfs.storagenode.controller;

import com.atlasfs.storagenode.storage.ChunkStorage;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.atlasfs.storagenode.config.NodeConfig;
import com.atlasfs.storagenode.model.NodeHealth;
import com.atlasfs.storagenode.model.NodeInfo;
import com.atlasfs.storagenode.model.ObjectMetadata;
import com.atlasfs.storagenode.model.StorageMetrics;
import com.atlasfs.storagenode.service.ObjectService;

import java.io.IOException;
import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.http.ContentDisposition;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ContentDisposition;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Optional;

@RestController
@RequestMapping("/api/objects")
public class ObjectController {

    private final ChunkStorage chunkStorage;
    private final ObjectService objectService;
    private final NodeConfig nodeConfig;

    public ObjectController(ObjectService objectService, NodeConfig nodeConfig, ChunkStorage chunkStorage) {
        this.objectService = objectService;
        this.nodeConfig = nodeConfig;
        this.chunkStorage = chunkStorage;
    }

    @PostMapping
    public ResponseEntity<ObjectMetadata> uploadObject(
            @RequestParam("file") MultipartFile file) throws IOException {

        try {
            ObjectMetadata metadata = objectService.createObject(
                    file.getBytes(),
                    file.getOriginalFilename(),
                    file.getContentType());

            return ResponseEntity.ok(metadata);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{objectId}")
    public ResponseEntity<byte[]> downloadObject(
            @PathVariable String objectId) throws IOException {

        Optional<ObjectMetadata> result = objectService.findObjectMetadata(objectId);

        if (result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ObjectMetadata metadata = result.get();
        byte[] data = objectService.getObject(metadata);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(
                MediaType.parseMediaType(metadata.getContentType()));
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(metadata.getFileName())
                        .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    @DeleteMapping("/{objectId}")
    public ResponseEntity<Void> deleteObject(
            @PathVariable String objectId) throws IOException {

        Optional<ObjectMetadata> result = objectService.findObjectMetadata(objectId);

        if (result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        objectService.deleteObject(result.get());

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ObjectMetadata>> getAllObjects() {
        List<ObjectMetadata> objects = objectService.getAllObjects();
        return ResponseEntity.ok(objects);
    }

    @GetMapping("/{objectId}/metadata")
    public ResponseEntity<ObjectMetadata> getObjectMetadata(
            @PathVariable String objectId) {

        Optional<ObjectMetadata> metadata = objectService.findObjectMetadata(objectId);

        return metadata
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/node-id")
    public ResponseEntity<String> getNodeId() {
        return ResponseEntity.ok(nodeConfig.getNodeId());
    }

    @GetMapping("/node/info")
    public ResponseEntity<NodeInfo> getNodeInfo() {
        return ResponseEntity.ok(nodeConfig.getNodeInfo());
    }

    @GetMapping("/node/health")
    public ResponseEntity<NodeHealth> getNodeHealth() {
        return ResponseEntity.ok(nodeConfig.getNodeHealth());
    }

    @GetMapping("/node/metrics")
    public ResponseEntity<StorageMetrics> getStorageMetrics() throws IOException {
        return ResponseEntity.ok(chunkStorage.getStorageMetrics());
    }

}
