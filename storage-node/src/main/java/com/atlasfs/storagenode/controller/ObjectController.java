package com.atlasfs.storagenode.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.atlasfs.storagenode.model.ObjectMetadata;
import com.atlasfs.storagenode.service.ObjectService;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

}
