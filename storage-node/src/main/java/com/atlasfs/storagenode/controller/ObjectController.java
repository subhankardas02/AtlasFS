package com.atlasfs.storagenode.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.atlasfs.storagenode.model.ObjectMetadata;
import com.atlasfs.storagenode.service.ObjectService;

import java.io.IOException;
import org.springframework.http.HttpHeaders;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.http.ContentDisposition;
import org.springframework.http.ResponseEntity;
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

    private final ObjectService objectService;

    public ObjectController(ObjectService objectService) {
        this.objectService = objectService;
    }

    @PostMapping
    public ResponseEntity<ObjectMetadata> uploadObject(
            @RequestParam("file") MultipartFile file) throws IOException {

        ObjectMetadata metadata = objectService.createObject(
                file.getBytes(),
                file.getOriginalFilename(),
                file.getContentType());

        return ResponseEntity.ok(metadata);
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

}
