
package com.atlasfs.metadataservice.client;

import com.atlasfs.metadataservice.model.StorageNode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StorageNodeClient {

    private final RestClient restClient;

    public StorageNodeClient(
            @Value("${atlasfs.storage-node.url}") String storageNodeUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(storageNodeUrl)
                .build();
    }

    private RestClient getClient(StorageNode node) {

        String nodeUrl = "http://" + node.getHost() + ":" + node.getPort();

        return RestClient.builder()
                .baseUrl(nodeUrl)
                .build();
    }

    public boolean chunkExists(StorageNode node, String chunkId) {
        return getClient(node).get()
                .uri("/api/chunks/{chunkId}/exists", chunkId)
                .retrieve()
                .body(Boolean.class);
    }

    public byte[] getChunk(StorageNode node, String chunkId) {
        return getClient(node).get()
                .uri("/api/chunks/{chunkId}", chunkId)
                .retrieve()
                .body(byte[].class);
    }

    public void putChunk(StorageNode node, String chunkId, byte[] data) {
        getClient(node).put()
                .uri("/api/chunks/{chunkId}", chunkId)
                .body(data)
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteChunk(StorageNode node, String chunkId) {
        getClient(node).delete()
                .uri("/api/chunks/{chunkId}", chunkId)
                .exchange((request, response) -> {
                    if (response.getStatusCode().isError()
                            && response.getStatusCode().value() != 404) {
                        throw new IllegalStateException(
                                "Failed to delete chunk: " + response.getStatusCode());
                    }
                    return null;
                });
    }

    public boolean chunkExists(String chunkId) {
        return restClient.get()
                .uri("/api/chunks/{chunkId}/exists", chunkId)
                .retrieve()
                .body(Boolean.class);
    }

    public byte[] getChunk(String chunkId) {
        return restClient.get()
                .uri("/api/chunks/{chunkId}", chunkId)
                .retrieve()
                .body(byte[].class);
    }

    public void putChunk(String chunkId, byte[] data) {
        restClient.put()
                .uri("/api/chunks/{chunkId}", chunkId)
                .body(data)
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteChunk(String chunkId) {
        restClient.delete()
                .uri("/api/chunks/{chunkId}", chunkId)
                .exchange((request, response) -> {
                    if (response.getStatusCode().isError()
                            && response.getStatusCode().value() != 404) {
                        throw new IllegalStateException(
                                "Failed to delete chunk: " + response.getStatusCode());
                    }
                    return null;
                });
    }
}
