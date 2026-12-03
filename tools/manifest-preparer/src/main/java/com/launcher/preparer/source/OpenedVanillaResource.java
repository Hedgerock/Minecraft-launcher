package com.launcher.preparer.source;

import com.launcher.preparer.validation.VanillaResourceUriValidator;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Objects;

public final class OpenedVanillaResource implements Closeable {

    private final URI uri;
    private final InputStream input;

    public OpenedVanillaResource(
            URI uri,
            InputStream input
    ) {
        this.uri = VanillaResourceUriValidator.requireValid(uri);
        this.input = Objects.requireNonNull(input, "input");
    }

    public URI getUri() {
        return uri;
    }

    public InputStream getInput() {
        return input;
    }

    @Override
    public void close() throws IOException {
        input.close();
    }
}
