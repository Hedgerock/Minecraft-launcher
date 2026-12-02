package com.launcher.preparer.verifier;

import com.launcher.preparer.model.VanillaAssetObject;
import com.launcher.preparer.model.VerifiedVanillaAssetObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public final class VanillaAssetObjectVerifier {

    public VerifiedVanillaAssetObject verify(
            VanillaAssetObject expected,
            InputStream input
    ) throws IOException {
        Objects.requireNonNull(expected, "expected");

        String sha256 = VanillaResourceIntegrityVerifier.verify(
                input,
                expected.size(),
                expected.sha1(),
                reason -> new VanillaAssetObjectIntegrityException("Asset " + reason)
        );

        return new VerifiedVanillaAssetObject(expected, sha256);
    }
}
