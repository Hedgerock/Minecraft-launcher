package com.launcher.preparer;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.launcher.preparer.model.VanillaClientArtifactMetadata;

import java.io.IOException;
import java.net.URI;
import java.util.Objects;

public final class VanillaClientArtifactMetadataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public VanillaClientArtifactMetadata read(
            byte[] versionJson,
            String expectedVersion
    ) {
        Objects.requireNonNull(versionJson, "versionJson");
        Objects.requireNonNull(expectedVersion, "expectedVersion");

        if (expectedVersion.isBlank()) {
            throw new IllegalArgumentException("expectedVersion must not be blank");
        }

        final JsonNode root;

        try {
            root = requireObject(MAPPER.readTree(versionJson), "Version metadata");
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid version metadata JSON", e);
        }

        String version = requireText(root.get("id"), "id");
        if (!expectedVersion.equals(version)) {
            throw new IllegalArgumentException("Version metadata id does not match the expected version");
        }

        JsonNode downloads = requireObject(root.get("downloads"), "downloads");
        JsonNode client = requireObject(downloads.get("client"), "client");

        String url = requireText(client.get("url"), "downloads.client.url");
        String sha1 = requireText(client.get("sha1"), "downloads.client.sha1");

        JsonNode size = client.get("size");

        if (size == null || !size.isIntegralNumber() || !size.canConvertToLong()) {
            throw new IllegalArgumentException(
                    "downloads.client.size must be an integer within the long range"
            );
        }

        return new VanillaClientArtifactMetadata(
                URI.create(url),
                size.longValue(),
                sha1
        );
    }

    private JsonNode requireObject(JsonNode node, String name) {
        if (node == null || !node.isObject()) {
            throw new IllegalArgumentException(name + " must be an object");
        }

        return node;
    }

    private String requireText(JsonNode node, String name) {
        if (node == null || !node.isTextual()) {
            throw new IllegalArgumentException(name + " must be a string");
        }

        return node.textValue();
    }
}
