
package com.atlasfs.metadataservice.client;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StorageNodeClientTest {

    private HttpServer server;
    private StorageNodeClient storageNodeClient;

    @BeforeEach
    void setUp() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0);

        server.createContext("/api/chunks", exchange -> {

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (method.equals("GET") && path.endsWith("/exists")) {

                byte[] response = "true".getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders()
                        .set("Content-Type", "application/json");

                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);

            } else if (method.equals("GET")) {

                byte[] response = "test chunk data".getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders()
                        .set("Content-Type", "application/octet-stream");

                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);

            } else {

                exchange.sendResponseHeaders(204, -1);
            }

            exchange.close();
        });

        server.start();

        String url = "http://localhost:" +
                server.getAddress().getPort();

        storageNodeClient = new StorageNodeClient(url);
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldCheckWhetherChunkExists() {

        boolean result = storageNodeClient.chunkExists("test-chunk");

        assertTrue(result);
    }

    @Test
    void shouldRetrieveChunkData() {

        byte[] result = storageNodeClient.getChunk("test-chunk");

        assertArrayEquals(
                "test chunk data".getBytes(StandardCharsets.UTF_8),
                result);
    }

    @Test
    void shouldUploadChunk() {

        assertDoesNotThrow(() -> storageNodeClient.putChunk(
                "test-chunk",
                "upload data".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void shouldDeleteChunk() {

        assertDoesNotThrow(() -> storageNodeClient.deleteChunk("test-chunk"));
    }
}
