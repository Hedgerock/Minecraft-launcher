package com.launcher.preparer.verifier;

import com.launcher.preparer.model.VerifiedVanillaClientArtifact;
import com.launcher.preparer.model.VanillaClientArtifactMetadata;
import com.launcher.preparer.support.CloseTrackingInputStream;
import com.launcher.preparer.support.TestDigests;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.net.URI;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VanillaClientArtifactVerifierTest {

    private static final URI CLIENT_URI = URI.create("https://example.test/client.jar");

    private final VanillaClientArtifactVerifier verifier = new VanillaClientArtifactVerifier();

    @Test
    void should_return_sha256_when_client_bytes_match() throws IOException {
        //given
        byte[] bytes = new byte[20_000];
        Arrays.fill(bytes, (byte) 7);
        VanillaClientArtifactMetadata expected = metadata(bytes);

        //when
        VerifiedVanillaClientArtifact result = verifier.verify(
                expected, new ByteArrayInputStream(bytes)
        );

        //then
        assertEquals(expected, result.metadata());
        assertEquals(TestDigests.sha256(bytes), result.sha256());
    }

    @Test
    void should_reject_client_body_shorter_than_expected() {
        //given
        byte[] bytes = {1, 2, 3};
        VanillaClientArtifactMetadata expected = new VanillaClientArtifactMetadata(
                CLIENT_URI, bytes.length + 1L, TestDigests.sha1(bytes)
        );

        //when & then
        IOException failure = assertThrows(
                IOException.class,
                () -> verifier.verify(expected, new ByteArrayInputStream(bytes))
        );

        assertEquals("Client artifact size mismatch", failure.getMessage());
    }

    @Test
    void should_reject_extra_byte_after_matching_client_prefix() throws IOException {
        //given
        byte[] bytes = {1, 2, 3};
        VanillaClientArtifactMetadata expected = metadata(bytes);

        //when & then
        try (InputStream input = new SequenceInputStream(
                new ByteArrayInputStream(bytes),
                new ByteArrayInputStream(new byte[]{4})
        )) {
            IOException failure = assertThrows(
                    IOException.class,
                    () -> verifier.verify(expected, input)
            );

            assertEquals("Client artifact size mismatch", failure.getMessage());
        }
    }

    @Test
    void should_reject_client_sha1_mismatch_when_size_matches() {
        //given
        byte[] expectedBytes = {1, 2, 3};
        byte[] actualBytes = {1, 2, 4};

        //when & then
        IOException failure = assertThrows(
                IOException.class,
                () -> verifier.verify(
                        metadata(expectedBytes), new ByteArrayInputStream(actualBytes)
                )
        );

        assertEquals("Client artifact SHA-1 mismatch", failure.getMessage());
    }

    @Test
    void should_propagate_read_failure_without_wrapping() {
        //given
        IOException expected = new IOException("Read failed");
        InputStream input = new InputStream() {
            @Override
            public int read() throws IOException {
                throw expected;
            }
        };
        VanillaClientArtifactMetadata metadata = metadata(new byte[]{1});

        //when & then
        IOException actual = assertThrows(
                IOException.class,
                () -> verifier.verify(metadata, input)
        );

        assertSame(expected, actual);
    }

    @Test
    void should_leave_input_open_for_caller() throws IOException {
        //given
        byte[] bytes = {1, 2, 3};
        VanillaClientArtifactMetadata expected = metadata(bytes);

        //when & then
        try (CloseTrackingInputStream input = new CloseTrackingInputStream(bytes)) {
            verifier.verify(expected, input);

            assertFalse(input.wasCloseCalled());
        }
    }

    private static VanillaClientArtifactMetadata metadata(byte[] bytes) {
        return new VanillaClientArtifactMetadata(
                CLIENT_URI, bytes.length, TestDigests.sha1(bytes)
        );
    }
}
