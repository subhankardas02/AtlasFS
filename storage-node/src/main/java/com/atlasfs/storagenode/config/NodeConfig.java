package com.atlasfs.storagenode.config;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.atlasfs.storagenode.model.NodeHealth;
import com.atlasfs.storagenode.model.NodeInfo;

@Component
public class NodeConfig {
    private final long startTime = System.currentTimeMillis();
    @Value("${atlasfs.node.id}")
    private String nodeId;

    public String getNodeId() {
        return nodeId;
    }

    public NodeInfo getNodeInfo() {
        return new NodeInfo(
                nodeId,
                "ACTIVE",
                "LOCAL");
    }

    public long getUptime() {
        return System.currentTimeMillis() - startTime;
    }

    public NodeHealth getNodeHealth() {
        return new NodeHealth(
                nodeId,
                "UP",
                getUptime(),
                Instant.now().toString());
    }
}