package com.atlasfs.storagenode.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NodeConfig {

    @Value("${atlasfs.node.id}")
    private String nodeId;

    public String getNodeId() {
        return nodeId;
    }
}