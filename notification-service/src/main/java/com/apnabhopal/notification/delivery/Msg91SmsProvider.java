package com.apnabhopal.notification.delivery;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** PAID: MSG91 OTP API v5 (POST /api/v5/otp, header authkey). SMS only; we pass our own OTP. */
public class Msg91SmsProvider implements OtpDeliveryProvider {

    private final String authKey;
    private final String templateId;
    private final HttpClient http;
    private final Duration requestTimeout;

    public Msg91SmsProvider(String authKey, String templateId, long connectTimeoutMs, long requestTimeoutMs) {
        if (authKey == null || authKey.isBlank() || templateId == null || templateId.isBlank()) {
            throw new IllegalStateException("OTP_PROVIDER=msg91 ke liye MSG91_AUTH_KEY aur MSG91_TEMPLATE_ID set karein");
        }
        this.authKey = authKey;
        this.templateId = templateId;
        this.http = HttpSupport.client(connectTimeoutMs);
        this.requestTimeout = Duration.ofMillis(requestTimeoutMs);
    }

    @Override
    public String name() {
        return "msg91";
    }

    @Override
    public boolean supports(OtpChannel channel) {
        return channel == OtpChannel.SMS;
    }

    @Override
    public void send(OtpChannel channel, String mobile, String otp) {
        String url = "https://control.msg91.com/api/v5/otp"
                + "?template_id=" + URLEncoder.encode(templateId, StandardCharsets.UTF_8)
                + "&mobile=91" + mobile + "&otp=" + otp + "&otp_length=" + otp.length();
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(requestTimeout)
                .header("authkey", authKey)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();
        HttpResponse<String> res = HttpSupport.send(http, req, name());
        HttpSupport.checkStatus(res, name());
        if (!res.body().replace(" ", "").contains("\"type\":\"success\"")) {
            throw new OtpDeliveryException("MSG91 ne SMS reject kiya (template/DLT/balance check karein)", false);
        }
    }
}
