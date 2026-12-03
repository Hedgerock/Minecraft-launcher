package com.launcher.preparer.source;

import com.launcher.preparer.model.VanillaClientArtifactMetadata;
import com.launcher.preparer.model.VerifiedVanillaClientArtifact;
import com.launcher.preparer.support.CloseTrackingInputStream;
import com.launcher.preparer.support.TestDigests;
import com.launcher.preparer.verifier.VanillaClientArtifactVerifier;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpVanillaClientArtifactLoaderTest {

    private static final URI CLIENT_URI = URI.create(
            "https://example.test/client.jar?revision=1"
    );

    @Test
    void should_reject_client_before_fetching_when_expected_size_exceeds_limit() {
        //given
        VanillaClientArtifactMetadata expected = metadata(new byte[]{1, 2, 3});
        HttpVanillaClientArtifactLoader loader = loader(uri -> {
            throw new AssertionError("Unexpected request: " + uri);
        }, 2);

        //when & then
        assertThrows(IllegalArgumentException.class, () -> loader.load(expected));
    }

    @Test
    void should_return_verified_client_when_expected_size_equals_limit() throws IOException {
        //given
        byte[] bytes = {1, 2, 3};
        VanillaClientArtifactMetadata expected = metadata(bytes);
        CloseTrackingInputStream body = new CloseTrackingInputStream(bytes);
        List<URI> requestedUris = new ArrayList<>();

        HttpVanillaClientArtifactLoader loader = loader(uri -> {
            requestedUris.add(uri);
            return new VanillaResourceResponseFetcher.Response(200, body);
        }, bytes.length);

        //when
        VerifiedVanillaClientArtifact result = loader.load(expected);

        //then
        assertEquals(List.of(CLIENT_URI), requestedUris);
        assertEquals(expected, result.metadata());
        assertEquals(TestDigests.sha256(bytes), result.sha256());
        assertTrue(body.wasCloseCalled());
    }

    @Test
    void should_stop_after_first_extra_byte_and_close_body() {
        //given
        byte[] prefix = {1, 1, 1};
        VanillaClientArtifactMetadata expected = metadata(prefix);
        AtomicInteger bytesRead = new AtomicInteger();
        AtomicBoolean closeCalled = new AtomicBoolean();

        InputStream body = new InputStream() {
            @Override
            public int read() {
                if (bytesRead.incrementAndGet() > prefix.length + 1) {
                    throw new AssertionError("Read past the first extra byte");
                }

                return 1;
            }

            @Override
            public void close() {
                closeCalled.set(true);
            }
        };

        HttpVanillaClientArtifactLoader loader = loader(
                uri -> new VanillaResourceResponseFetcher.Response(200, body),
                prefix.length
        );

        //when & then
        IOException failure = assertThrows(IOException.class, () -> loader.load(expected));

        assertEquals("Client artifact size mismatch", failure.getMessage());
        assertEquals(prefix.length + 1, bytesRead.get());
        assertTrue(closeCalled.get());
    }

    @Test
    void should_close_body_when_client_sha1_does_not_match() {
        //given
        VanillaClientArtifactMetadata expected = metadata(new byte[]{1, 2, 3});
        CloseTrackingInputStream body = new CloseTrackingInputStream(new byte[]{1, 2, 4});

        HttpVanillaClientArtifactLoader loader = loader(
                uri -> new VanillaResourceResponseFetcher.Response(200, body),
                expected.size()
        );

        //when & then
        IOException failure = assertThrows(IOException.class, () -> loader.load(expected));

        assertEquals("Client artifact SHA-1 mismatch", failure.getMessage());
        assertTrue(body.wasCloseCalled());
    }

    private static HttpVanillaClientArtifactLoader loader(
            VanillaResourceResponseFetcher fetcher,
            long maxClientBytes
    ) {
        return new HttpVanillaClientArtifactLoader(
                new HttpVanillaResourceSource(fetcher),
                new VanillaClientArtifactVerifier(),
                maxClientBytes
        );
    }

    private static VanillaClientArtifactMetadata metadata(byte[] bytes) {
        return new VanillaClientArtifactMetadata(CLIENT_URI, bytes.length, TestDigests.sha1(bytes));
    }
}
