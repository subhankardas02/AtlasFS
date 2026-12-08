
package com.atlasfs.metadataservice.repository;

import com.atlasfs.metadataservice.model.ChunkReplica;
import com.atlasfs.metadataservice.model.ObjectChunk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChunkReplicaRepository
        extends JpaRepository<ChunkReplica, Long> {

    List<ChunkReplica> findByObjectChunk(ObjectChunk objectChunk);

    List<ChunkReplica> findByStorageNode_NodeId(String nodeId);

    boolean existsByObjectChunkAndStorageNode_NodeId(
            ObjectChunk objectChunk, String nodeId);

    void deleteByObjectChunk(ObjectChunk objectChunk);
}
