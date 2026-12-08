
package com.atlasfs.metadataservice.controller;

import com.atlasfs.metadataservice.model.NodeStatus;
import com.atlasfs.metadataservice.model.StorageNode;
import com.atlasfs.metadataservice.service.StorageNodeService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nodes")
public class StorageNodeController {

    private final StorageNodeService storageNodeService;

    public StorageNodeController(StorageNodeService storageNodeService) {
        this.storageNodeService = storageNodeService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<StorageNode> registerNode(
            @RequestBody StorageNode node) {

        StorageNode registeredNode = storageNodeService.registerNode(
                node.getNodeId(),
                node.getHost(),
                node.getPort()
        );

        return ResponseEntity.ok(registeredNode);
    }

    @GetMapping
    public ResponseEntity<List<StorageNode>> getAllNodes() {
        return ResponseEntity.ok(storageNodeService.getAllNodes());
    }

    @GetMapping("/active")
    public ResponseEntity<List<StorageNode>> getActiveNodes() {
        return ResponseEntity.ok(storageNodeService.getActiveNodes());
    }

    @PutMapping("/{nodeId}/status")
    public ResponseEntity<Void> updateNodeStatus(
            @PathVariable String nodeId,
            @RequestParam NodeStatus status) {

        storageNodeService.updateNodeStatus(nodeId, status);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{nodeId}/heartbeat")
    public ResponseEntity<Void> updateHeartbeat(
            @PathVariable String nodeId) {

        storageNodeService.updateHeartbeat(nodeId);
        return ResponseEntity.noContent().build();
    }
}
