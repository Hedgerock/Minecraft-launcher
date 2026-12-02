package com.launcher.preparer.model;

import com.launcher.preparer.validation.VanillaResourceUriValidator;

import java.net.URI;
import java.util.Objects;

public record PreparedVanillaAssetObject(
        VerifiedVanillaAssetObject verified,
        URI uri
) {

    public PreparedVanillaAssetObject {
        Objects.requireNonNull(verified, "verified");
        VanillaResourceUriValidator.requireValid(uri);
    }
}
