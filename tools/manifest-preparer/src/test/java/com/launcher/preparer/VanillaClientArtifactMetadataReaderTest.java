package com.launcher.preparer;

import com.launcher.preparer.model.VanillaClientArtifactMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VanillaClientArtifactMetadataReaderTest {

    private static final String VERSION = "1.21.1";
    private static final String SHA1 = "a".repeat(40);
    private static final URI CLIENT_URI = URI.create("https://example.test/client.jar");

    private final VanillaClientArtifactMetadataReader reader = new VanillaClientArtifactMetadataReader();

    @Test
    void should_read_client_metadata_when_server_download_is_present() {
        //given
        byte[] versionJson = getVersionJson("123");

        //when
        VanillaClientArtifactMetadata result = reader.read(versionJson, VERSION);

        //then
        assertEquals(
                new VanillaClientArtifactMetadata(CLIENT_URI, 123L, SHA1),
                result
        );
    }

    @Test
    void should_reject_metadata_when_version_does_not_match() {
        //given
        byte[] versionJson = getVersionJson("123");

        //when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.read(versionJson, "1.21.2")
        );
    }

    @Test
    void should_reject_metadata_when_client_download_is_missing() {
        //given
        byte[] versionJson = """
        {"id": "%s", "downloads": {"server": {}}}
        """.formatted(VERSION).getBytes(StandardCharsets.UTF_8);

        //when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.read(versionJson, VERSION)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"123\"", "123.5", "9223372036854775808"})
    void should_reject_client_size_when_it_is_not_a_long_integer(String sizeJson) {
        //given
        byte[] versionJson = getVersionJson(sizeJson);

        //when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.read(versionJson, VERSION)
        );
    }

    private byte[] getVersionJson(String sizeJson) {
        return """
                {
                    "id": "%s",
                    "downloads": {
                        "server": {"url": "https://example.test/server.jar"},
                        "client": {"url": "%s", "size": %s, "sha1": "%s"}
                    }
                }
                """.formatted(VERSION, CLIENT_URI, sizeJson, SHA1)
                .getBytes(StandardCharsets.UTF_8);
    }
}
