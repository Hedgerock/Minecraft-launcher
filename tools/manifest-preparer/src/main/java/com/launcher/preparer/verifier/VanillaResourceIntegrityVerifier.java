package com.launcher.preparer.verifier;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.function.Function;

final class VanillaResourceIntegrityVerifier {

    private static final int BUFFER_SIZE = 8192;
    private static final String SHA_1_ALGORITHM = "SHA-1";
    private static final String SHA_256_ALGORITHM = "SHA-256";

    private VanillaResourceIntegrityVerifier() {
    }

    static String verify(
            InputStream input,
            long expectedSize,
            String expectedSha1,
            Function<String, IOException> integrityFailure
    ) throws IOException {
        Objects.requireNonNull(input, "input");

        MessageDigest sha1 = digest(SHA_1_ALGORITHM);
        MessageDigest sha256 = digest(SHA_256_ALGORITHM);

        byte[] buffer = new byte[BUFFER_SIZE];
        long totalSize = 0;

        while (true) {
            long remaining = expectedSize - totalSize;
            int readLimit = remaining < buffer.length
                    ? (int) remaining + 1
                    : buffer.length;

            int count = input.read(buffer, 0, readLimit);

            if (count == -1) {
                break;
            }

            if (count > remaining) {
                throw integrityFailure.apply("size mismatch");
            }

            totalSize += count;
            sha1.update(buffer, 0, count);
            sha256.update(buffer, 0, count);
        }

        if (totalSize != expectedSize) {
            throw integrityFailure.apply("size mismatch");
        }

        String actualSha1 = HexFormat.of().formatHex(sha1.digest());

        if (!expectedSha1.equals(actualSha1)) {
            throw integrityFailure.apply("SHA-1 mismatch");
        }

        return HexFormat.of().formatHex(sha256.digest());
    }

    private static MessageDigest digest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(algorithm + " is unavailable");
        }
    }
}
