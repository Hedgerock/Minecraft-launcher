package com.launcher.preparer.source;

import com.launcher.preparer.model.VanillaClientArtifactMetadata;
import com.launcher.preparer.model.VerifiedVanillaClientArtifact;
import com.launcher.preparer.verifier.VanillaClientArtifactVerifier;

import java.io.IOException;
import java.util.Objects;

public class HttpVanillaClientArtifactLoader {

    private final HttpVanillaResourceSource source;
    private final VanillaClientArtifactVerifier verifier;
    private final long maxClientBytes;

    public HttpVanillaClientArtifactLoader(
            HttpVanillaResourceSource source,
            VanillaClientArtifactVerifier verifier,
            long maxClientBytes
    ) {
        this.source = Objects.requireNonNull(source, "source");
        this.verifier = Objects.requireNonNull(verifier, "verifier");

        if (maxClientBytes <= 0) {
            throw new IllegalArgumentException("maxClientBytes must be positive");
        }

        this.maxClientBytes = maxClientBytes;
    }

    public VerifiedVanillaClientArtifact load(
            VanillaClientArtifactMetadata expected
    ) throws IOException {
        Objects.requireNonNull(expected, "expected");

        if (expected.size() > maxClientBytes) {
            throw new IllegalArgumentException(
                    "Expected client artifact size exceeds maxClientBytes"
            );
        }

        try (OpenedVanillaResource resource = source.open(expected.uri())) {
            return verifier.verify(expected, resource.getInput());
        }
    }
}
