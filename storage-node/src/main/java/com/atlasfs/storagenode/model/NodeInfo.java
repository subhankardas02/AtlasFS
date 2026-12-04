package com.atlasfs.storagenode.model;

public class NodeInfo {
    private String nodeId;
    private String status;
    private String storageType;
    

    public NodeInfo(String nodeId, String status, String storageType) {
        this.nodeId = nodeId;
        this.status = status;
        this.storageType = storageType;
    }
    public String getNodeId() {
        return nodeId;
    }
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public String getStorageType() {
        return storageType;
    }
    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }
    
    
}
