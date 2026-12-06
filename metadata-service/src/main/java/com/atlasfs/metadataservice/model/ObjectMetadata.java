package com.atlasfs.metadataservice.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "objects")
public class ObjectMetadata {
    @Id
    @NotBlank
    private String objectId;
    @NotBlank
    @Column(nullable = false)
    private String fileName;
    @NotBlank
    @Column(nullable = false)
    private String contentType;
    @Positive
    @Column(nullable = false)
    private long size;
    @Pattern(regexp = "^[a-fA-F0-9]{64}$")
    @Column(nullable = false, length = 64)
    private String checksum;
    @Positive
    @Column(nullable = false)
    private int totalChunks;
    @NotNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "objectMetadata", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ObjectChunk> chunks = new ArrayList<>();

    public ObjectMetadata() {
    }

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public int getTotalChunks() {
        return totalChunks;
    }

    public void setTotalChunks(int totalChunks) {
        this.totalChunks = totalChunks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<ObjectChunk> getChunks() {
        return chunks;
    }

    public void setChunks(List<ObjectChunk> chunks) {
        this.chunks = chunks;
    }

    public void addChunk(ObjectChunk chunk) {
        chunks.add(chunk);
        chunk.setObjectMetadata(this);
    }

}
