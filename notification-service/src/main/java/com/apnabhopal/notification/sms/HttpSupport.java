package com.apnabhopal.notification.sms;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

/** Shared HTTP call with timeouts; turns network problems into retryable errors. */
final class HttpSupport {

    private HttpSupport() {
    }

    static HttpClient client(long connectTimeoutMs) {
        return HttpClient.newBuilder().connectTimeout(Duration.ofMillis(connectTimeoutMs)).build();
    }

    static HttpResponse<String> send(HttpClient http, HttpRequest req, String provider) {
        try {
            return http.send(req, HttpResponse.BodyHandlers.ofString());
        } catch (HttpTimeoutException e) {
            throw new SmsProviderException(provider + " timeout", true, e);
        } catch (IOException e) {
            throw new SmsProviderException(provider + " se connect nahi ho paya", true, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SmsProviderException(provider + " call interrupt ho gayi", false, e);
        }
    }

    /** 429 and 5xx are worth retrying; other 4xx mean bad config/request. */
    static void checkStatus(HttpResponse<String> res, String provider) {
        int s = res.statusCode();
        if (s == 429 || s >= 500) {
            throw new SmsProviderException(provider + " HTTP " + s, true);
        }
        if (s >= 400) {
            throw new SmsProviderException(provider + " ne request reject ki (HTTP " + s + ")", false);
        }
    }
}
