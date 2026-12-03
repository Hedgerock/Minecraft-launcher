package com.launcher.preparer.source;

import com.launcher.preparer.validation.VanillaResourceUriValidator;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Objects;

public final class HttpVanillaResourceSource {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofMinutes(2);

    private final VanillaResourceResponseFetcher fetcher;

    public HttpVanillaResourceSource() {
        this(defaultFetcher());
    }

    HttpVanillaResourceSource(VanillaResourceResponseFetcher fetcher) {
        this.fetcher = Objects.requireNonNull(fetcher, "fetcher");
    }

    public OpenedVanillaResource open(URI uri) throws IOException {
        URI resourceUri = VanillaResourceUriValidator.requireValid(uri);

        final VanillaResourceResponseFetcher.Response response;

        try {
            response = fetcher.fetch(resourceUri);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(
                    "Vanilla asset resource request interrupted",
                    e
            );
        }

        if (response.statusCode() != 200) {
            try (InputStream ignored = response.body()) {
                throw new IOException(
                        "Unexpected vanilla asset HTTP status: " + response.statusCode()
                );
            }
        }

        return new OpenedVanillaResource(
                resourceUri,
                response.body()
        );
    }

    private static VanillaResourceResponseFetcher defaultFetcher() {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        return new DeadlineVanillaResourceResponseFetcher(client, REQUEST_TIMEOUT);
    }
}
