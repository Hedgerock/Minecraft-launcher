package com.launcher.preparer.model;

import com.launcher.preparer.validation.VanillaResourceUriValidator;

import java.net.URI;
import java.util.Objects;
import java.util.regex.Pattern;

public record VanillaClientArtifactMetadata(
        URI uri,
        long size,
        String sha1
) {
    private static final Pattern SHA1_PATTERN = Pattern.compile("[0-9a-f]{40}");

    public VanillaClientArtifactMetadata {
        VanillaResourceUriValidator.requireValid(uri);
        Objects.requireNonNull(sha1, "sha1");

        if (size <= 0) {
            throw new IllegalArgumentException("Client artifact must be positive");
        }

        if (!SHA1_PATTERN.matcher(sha1).matches()) {
            throw new IllegalArgumentException(
                    "sha1 must contain 40 lowercase hexadecimal characters"
            );
        }
    }
}
