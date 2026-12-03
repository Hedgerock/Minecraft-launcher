package com.launcher.preparer.source;

import com.launcher.model.manifest.FileEntry;
import com.launcher.preparer.VanillaClientArtifactMetadataReader;
import com.launcher.preparer.VanillaClientArtifactPreparer;
import com.launcher.preparer.support.CloseTrackingInputStream;
import com.launcher.preparer.support.TestDigests;
import com.launcher.preparer.verifier.VanillaClientArtifactVerifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VanillaClientArtifactPreparationIntegrationTest {

    private static final String VERSION = "1.21.1";
    private static final URI CLIENT_URI =
            URI.create("https://example.test/download/client.jar?revision=1");

    @Test
    void should_prepare_manifest_file_entry_from_verified_client_bytes() throws IOException {
        //given
        byte[] bytes = {1, 2, 3};
        byte[] versionJson = versionJson(VERSION, bytes);
        CloseTrackingInputStream body = new CloseTrackingInputStream(bytes);
        List<URI> requestUris = new ArrayList<>();

        VanillaClientArtifactPreparer preparer = preparer(uri -> {
            requestUris.add(uri);
            return new VanillaResourceResponseFetcher.Response(200, body);
        });

        //when
        FileEntry result = preparer.prepare(VERSION, versionJson);

        //then
        assertEquals(
                new FileEntry(
                        "versions/1.21.1/client.jar",
                        TestDigests.sha256(bytes),
                        bytes.length,
                        CLIENT_URI.toString()
                ),
                result
        );
        assertEquals(List.of(CLIENT_URI), requestUris);
        assertTrue(body.wasCloseCalled());
    }

    @Test
    void should_reject_metadata_before_fetching_when_version_does_not_match() {
        //given
        byte[] versionJson = versionJson("1.21.2", new byte[]{1, 2, 3});
        VanillaClientArtifactPreparer preparer = preparerRejectingRequests();

        //when & then
        IllegalArgumentException failure = assertThrows(
                IllegalArgumentException.class,
                () -> preparer.prepare(VERSION, versionJson)
        );

        assertEquals(
                "Version metadata id does not match the expected version",
                failure.getMessage()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"../1.21.1", "1.21.1/other", "CON", "1.21.1-rc1"})
    void should_reject_unsupported_version_id_before_fetching(String versionId) {
        //given
        byte[] versionJson = versionJson(versionId, new byte[]{1, 2, 3});
        VanillaClientArtifactPreparer preparer = preparerRejectingRequests();

        //when & then
        IllegalArgumentException failure = assertThrows(
                IllegalArgumentException.class,
                () -> preparer.prepare(versionId, versionJson)
        );

        assertEquals("Invalid versionId for client artifact path", failure.getMessage());
    }

    private static VanillaClientArtifactPreparer preparer(
            VanillaResourceResponseFetcher fetcher
    ) {
        HttpVanillaClientArtifactLoader loader = new HttpVanillaClientArtifactLoader(
                new HttpVanillaResourceSource(fetcher),
                new VanillaClientArtifactVerifier(),
                1024L
        );

        return new VanillaClientArtifactPreparer(
                new VanillaClientArtifactMetadataReader(),
                loader
        );
    }

    private static VanillaClientArtifactPreparer preparerRejectingRequests() {
        return preparer(uri -> {
           throw new AssertionError("Unexpected request: " + uri);
        });
    }

    private static byte[] versionJson(String versionId, byte[] bytes) {
        return """
                {
                    "id": "%s",
                    "downloads": {
                        "client": {
                            "url": "%s",
                            "size": %d,
                            "sha1": "%s"
                        }
                    }
                }
                """.formatted(versionId, CLIENT_URI, bytes.length, TestDigests.sha1(bytes))
                .getBytes(StandardCharsets.UTF_8);
    }
}
