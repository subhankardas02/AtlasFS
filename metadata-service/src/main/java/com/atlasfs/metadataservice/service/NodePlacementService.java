
package com.atlasfs.metadataservice.service;

import com.atlasfs.metadataservice.model.NodeStatus;
import com.atlasfs.metadataservice.model.StorageNode;
import com.atlasfs.metadataservice.repository.StorageNodeRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class NodePlacementService {

    private final StorageNodeRepository storageNodeRepository;
    private final int replicationFactor;

    public NodePlacementService(
            StorageNodeRepository storageNodeRepository,
            @Value("${atlasfs.replication.factor:2}") int replicationFactor) {

        this.storageNodeRepository = storageNodeRepository;
        this.replicationFactor = replicationFactor;
    }

    public List<StorageNode> selectNodes(String chunkId) {

        List<StorageNode> activeNodes =
                storageNodeRepository.findByStatus(NodeStatus.ACTIVE);

        activeNodes.sort(Comparator.comparing(StorageNode::getNodeId));

        if (activeNodes.size() < replicationFactor) {
            throw new IllegalStateException(
                    "Not enough active storage nodes for replication.");
        }

        int startIndex = Math.floorMod(chunkId.hashCode(), activeNodes.size());

        List<StorageNode> selectedNodes = new ArrayList<>();

        for (int i = 0; i < replicationFactor; i++) {
            int index = (startIndex + i) % activeNodes.size();
            selectedNodes.add(activeNodes.get(index));
        }

        return selectedNodes;
    }
}
