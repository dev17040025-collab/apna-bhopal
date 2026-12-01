package com.apnabhopal.notification.sms;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fast2SMS OTP route: POST https://www.fast2sms.com/dev/bulkV2
 * body {"route":"otp","variables_values":"<otp>","numbers":"<mobile>"}, header authorization: <api key>.
 * Success response contains "return": true.
 */
public class Fast2SmsProvider implements SmsProvider {

    private static final Logger log = LoggerFactory.getLogger(Fast2SmsProvider.class);
    private static final URI URL = URI.create("https://www.fast2sms.com/dev/bulkV2");

    private final String apiKey;
    private final HttpClient http;
    private final Duration requestTimeout;

    public Fast2SmsProvider(String apiKey, long connectTimeoutMs, long requestTimeoutMs) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("SMS_PROVIDER=fast2sms ke liye FAST2SMS_API_KEY set karein");
        }
        this.apiKey = apiKey;
        this.http = HttpSupport.client(connectTimeoutMs);
        this.requestTimeout = Duration.ofMillis(requestTimeoutMs);
    }

    @Override
    public String name() {
        return "fast2sms";
    }

    @Override
    public void sendOtp(String mobile, String otp) {
        // mobile and otp are already validated as digits only, so plain string building is safe here
        String json = "{\"route\":\"otp\",\"variables_values\":\"" + otp + "\",\"numbers\":\"" + mobile + "\"}";
        HttpRequest req = HttpRequest.newBuilder(URL)
                .timeout(requestTimeout)
                .header("authorization", apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> res = HttpSupport.send(http, req, name());
        HttpSupport.checkStatus(res, name());
        if (!res.body().replace(" ", "").contains("\"return\":true")) {
            log.warn("Fast2SMS rejected the request: HTTP {}", res.statusCode());
            throw new SmsProviderException("Fast2SMS ne SMS reject kiya (KYC/wallet/DLT check karein)", false);
        }
    }
}
