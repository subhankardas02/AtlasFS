
package com.atlasfs.metadataservice.service;

import com.atlasfs.metadataservice.model.ChunkReplica;
import com.atlasfs.metadataservice.model.ObjectChunk;
import com.atlasfs.metadataservice.model.StorageNode;
import com.atlasfs.metadataservice.repository.ChunkReplicaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChunkReplicaService {

    private final ChunkReplicaRepository chunkReplicaRepository;

    public ChunkReplicaService(ChunkReplicaRepository chunkReplicaRepository) {
        this.chunkReplicaRepository = chunkReplicaRepository;
    }

    @Transactional
    public ChunkReplica saveReplica(
            ObjectChunk objectChunk, StorageNode storageNode) {

        boolean exists = chunkReplicaRepository
                .existsByObjectChunkAndStorageNode_NodeId(
                        objectChunk, storageNode.getNodeId());

        if (exists) {
            throw new IllegalStateException(
                    "Replica already exists on this storage node.");
        }

        ChunkReplica replica = new ChunkReplica();

        replica.setObjectChunk(objectChunk);
        replica.setStorageNode(storageNode);
        replica.setCreatedAt(LocalDateTime.now());

        return chunkReplicaRepository.save(replica);
    }

    public List<ChunkReplica> getReplicas(ObjectChunk objectChunk) {
        return chunkReplicaRepository.findByObjectChunk(objectChunk);
    }

    public List<ChunkReplica> getReplicasByNode(String nodeId) {
        return chunkReplicaRepository.findByStorageNode_NodeId(nodeId);
    }

    @Transactional
    public void deleteReplicas(ObjectChunk objectChunk) {
        chunkReplicaRepository.deleteByObjectChunk(objectChunk);
    }
}
