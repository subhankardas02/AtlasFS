
package com.atlasfs.metadataservice.service;

import com.atlasfs.metadataservice.model.NodeStatus;
import com.atlasfs.metadataservice.model.StorageNode;
import com.atlasfs.metadataservice.repository.StorageNodeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StorageNodeService {

    private final StorageNodeRepository storageNodeRepository;

    public StorageNodeService(StorageNodeRepository storageNodeRepository) {
        this.storageNodeRepository = storageNodeRepository;
    }

    @Transactional
    public StorageNode registerNode(String nodeId, String host, int port) {

        StorageNode node = storageNodeRepository.findById(nodeId)
                .orElseGet(StorageNode::new);

        node.setNodeId(nodeId);
        node.setHost(host);
        node.setPort(port);
        node.setStatus(NodeStatus.ACTIVE);
        node.setLastHeartbeat(LocalDateTime.now());

        return storageNodeRepository.save(node);
    }

    public List<StorageNode> getAllNodes() {
        return storageNodeRepository.findAll();
    }

    public List<StorageNode> getActiveNodes() {
        return storageNodeRepository.findByStatus(NodeStatus.ACTIVE);
    }

    public void updateNodeStatus(String nodeId, NodeStatus status) {

        StorageNode node = storageNodeRepository.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Node not found"));

        node.setStatus(status);
        storageNodeRepository.save(node);
    }

    public void updateHeartbeat(String nodeId) {

        StorageNode node = storageNodeRepository.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Node not found"));

        node.setLastHeartbeat(LocalDateTime.now());
        node.setStatus(NodeStatus.ACTIVE);

        storageNodeRepository.save(node);
    }
}
