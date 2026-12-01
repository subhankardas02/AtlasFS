package com.atlasfs.storagenode.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "objects")
public class ObjectMetadata {
    @Id 
    @Column(name = "object_id")
    private String objectId;
    @Column(name = "file_name")
    private String fileName;
    @Column(name = "content_type")
    private String contentType;
    private long size;
    private String checksum;
    @Column(name = "total_chunks")
    private int totalChunks;
    @Column(name = "created_at")
    private Instant createdAt;

    public ObjectMetadata() {
    }

    public ObjectMetadata(String objectId, String fileName,
            String contentType, long size,
            String checksum, int totalChunks,
            Instant createdAt) {

        this.objectId = objectId;
        this.fileName = fileName;
        this.contentType = contentType;
        this.size = size;
        this.checksum = checksum;
        this.totalChunks = totalChunks;
        this.createdAt = createdAt;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

}
