package com.launcher.preparer;

import com.launcher.model.manifest.FileEntry;
import com.launcher.preparer.model.VanillaClientArtifactMetadata;
import com.launcher.preparer.model.VerifiedVanillaClientArtifact;
import com.launcher.preparer.source.HttpVanillaClientArtifactLoader;

import java.io.IOException;
import java.util.Objects;
import java.util.regex.Pattern;

public final class VanillaClientArtifactPreparer {

    private static final int MAX_VERSION_ID_LENGTH = 32;
    private static final Pattern RELEASE_VERSION_PATTERN = Pattern.compile("[0-9]+(?:\\.[0-9]+){1,2}");

    private final VanillaClientArtifactMetadataReader reader;
    private final HttpVanillaClientArtifactLoader loader;

    public VanillaClientArtifactPreparer(
            VanillaClientArtifactMetadataReader reader,
            HttpVanillaClientArtifactLoader loader
    ) {
        this.reader = Objects.requireNonNull(reader, "reader");
        this.loader = Objects.requireNonNull(loader, "loader");
    }

    public FileEntry prepare(
            String versionId,
            byte[] versionJson
    ) throws IOException {
        String targetPath = resolveClientArtifactPath(versionId);
        VanillaClientArtifactMetadata expected = reader.read(versionJson, versionId);
        VerifiedVanillaClientArtifact verified = loader.load(expected);

        return new FileEntry(
                targetPath,
                verified.sha256(),
                verified.metadata().size(),
                verified.metadata().uri().toString()
        );
    }

    private static String resolveClientArtifactPath(String versionId) {
        Objects.requireNonNull(versionId, "versionId");

        if (versionId.length() > MAX_VERSION_ID_LENGTH || !RELEASE_VERSION_PATTERN.matcher(versionId).matches()) {
            throw new IllegalArgumentException("Invalid versionId for client artifact path");
        }

        return "versions/" + versionId + "/client.jar";
    }
}
