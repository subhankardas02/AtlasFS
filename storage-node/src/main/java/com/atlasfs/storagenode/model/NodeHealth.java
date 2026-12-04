package com.atlasfs.storagenode.model;

public class NodeHealth {
    private String nodeId;
    private String status;
    private long uptime;
    private String timestamp;

    public NodeHealth(String nodeId, String status, long uptime, String timestamp) {
        this.nodeId = nodeId;
        this.status = status;
        this.uptime = uptime;
        this.timestamp = timestamp;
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

    public long getUptime() {
        return uptime;
    }

    public void setUptime(long uptime) {
        this.uptime = uptime;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

}
