package com.example.logistics;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;

class GraphIOInvalidTest {

    @Test
    void loadGraphFromJsonThrowsOnInvalidGraph() throws IOException {
        String json = """
                {
                  "vertices": 3,
                  "edges": [
                    { "from": 0, "to": 0 },
                    { "from": 1, "to": 2 }
                  ]
                }
                """;
        Path tmp = Files.createTempFile("bad-graph-self-loop", ".json");
        Files.writeString(tmp, json);
        assertThrows(IllegalArgumentException.class, () -> GraphIO.loadGraphFromJson(tmp.toString()));
        Files.deleteIfExists(tmp);
    }

    @Test
    void loadGraphFromJsonResourceMissingThrows() {
        assertThrows(IOException.class, () -> GraphIO.loadGraphFromJsonResource("/graphs/not-exist.json"));
    }

    @Test
    void loadGraphFromJsonResourceInvalidGraphThrows() {
        assertThrows(IllegalArgumentException.class, () -> GraphIO.loadGraphFromJsonResource("/graphs/bad.json"));
    }
}
