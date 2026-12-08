
package com.atlasfs.metadataservice.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "chunk_replicas",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"object_chunk_id", "storage_node_id"}
        )
    }
)
public class ChunkReplica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "object_chunk_id", nullable = false)
    private ObjectChunk objectChunk;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "storage_node_id", nullable = false)
    private StorageNode storageNode;

    private LocalDateTime createdAt;

    public ChunkReplica() {
    }

    public Long getId() {
        return id;
    }

    public ObjectChunk getObjectChunk() {
        return objectChunk;
    }

    public void setObjectChunk(ObjectChunk objectChunk) {
        this.objectChunk = objectChunk;
    }

    public StorageNode getStorageNode() {
        return storageNode;
    }

    public void setStorageNode(StorageNode storageNode) {
        this.storageNode = storageNode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
