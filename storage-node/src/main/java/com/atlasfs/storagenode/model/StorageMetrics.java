package com.atlasfs.storagenode.model;

public class StorageMetrics {
    private long totalStorageUsed;
    private long totalChunkCount;
    private long availableSpace;
    private long totalDiskSpace;
    public StorageMetrics(long totalStorageUsed, long totalChunkCount, long availableSpace, long totalDiskSpace) {
        this.totalStorageUsed = totalStorageUsed;
        this.totalChunkCount = totalChunkCount;
        this.availableSpace = availableSpace;
        this.totalDiskSpace = totalDiskSpace;
    }
    public long getTotalStorageUsed() {
        return totalStorageUsed;
    }
    public void setTotalStorageUsed(long totalStorageUsed) {
        this.totalStorageUsed = totalStorageUsed;
    }
    public long getTotalChunkCount() {
        return totalChunkCount;
    }
    public void setTotalChunkCount(long totalChunkCount) {
        this.totalChunkCount = totalChunkCount;
    }
    public long getAvailableSpace() {
        return availableSpace;
    }
    public void setAvailableSpace(long availableSpace) {
        this.availableSpace = availableSpace;
    }
    public long getTotalDiskSpace() {
        return totalDiskSpace;
    }
    public void setTotalDiskSpace(long totalDiskSpace) {
        this.totalDiskSpace = totalDiskSpace;
    }

    
}
