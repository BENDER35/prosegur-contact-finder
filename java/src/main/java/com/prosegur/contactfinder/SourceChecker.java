package com.prosegur.contactfinder;

import com.prosegur.contactfinder.Models.CheckResult;
import com.prosegur.contactfinder.Models.Source;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Best-effort reachability check for the public source URLs. */
public final class SourceChecker {
    private SourceChecker() {
    }

    public static List<CheckResult> check(List<Source> sources, int timeoutSeconds) {
        int timeout = Math.max(1, timeoutSeconds);
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeout))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<CheckResult>> futures = new ArrayList<>();
        for (Source source : sources) {
            futures.add(pool.submit(() -> checkOne(client, source, timeout)));
        }
        List<CheckResult> results = new ArrayList<>();
        for (Future<CheckResult> future : futures) {
            try {
                results.add(future.get());
            } catch (Exception e) {
                results.add(new CheckResult("", "", "", false, -1, e.getClass().getSimpleName()));
            }
        }
        pool.shutdownNow();
        return results;
    }

    private static CheckResult checkOne(HttpClient client, Source source, int timeout) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(source.url()))
                    .timeout(Duration.ofSeconds(timeout))
                    .header("User-Agent", "Mozilla/5.0 (compatible; ProsegurContactFinder/1.0; +https://github.com/BENDER35/prosegur-contact-finder)")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .GET()
                    .build();
            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            int code = response.statusCode();
            boolean ok = code >= 200 && code < 400;
            return new CheckResult(source.id(), source.title(), source.url(), ok, code, ok ? "" : "HTTP " + code);
        } catch (Exception e) {
            String message = e.getClass().getSimpleName();
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                message += ": " + e.getMessage().replace('\n', ' ');
            }
            if (message.length() > 160) message = message.substring(0, 157) + "...";
            return new CheckResult(source.id(), source.title(), source.url(), false, -1, message);
        }
    }
}
