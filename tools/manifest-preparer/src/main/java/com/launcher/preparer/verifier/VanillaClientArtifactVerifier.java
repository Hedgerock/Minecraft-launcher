package com.launcher.preparer.verifier;

import com.launcher.preparer.model.VerifiedVanillaClientArtifact;
import com.launcher.preparer.model.VanillaClientArtifactMetadata;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public final class VanillaClientArtifactVerifier {

    public VerifiedVanillaClientArtifact verify(
            VanillaClientArtifactMetadata expected,
            InputStream input
    ) throws IOException {
        Objects.requireNonNull(expected, "expected");

        String sha256 = VanillaResourceIntegrityVerifier.verify(
                input,
                expected.size(),
                expected.sha1(),
                reason -> new IOException("Client artifact " + reason)
        );

        return new VerifiedVanillaClientArtifact(expected, sha256);
    }
}
