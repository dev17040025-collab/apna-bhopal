package com.apnabhopal.service;

import com.apnabhopal.entity.OtpChannel;
import com.apnabhopal.exception.ApiException;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;

/**
 * Who is logging in: an email address (free email OTP) or a 10 digit Indian mobile number.
 * If both are sent, email wins.
 */
public record LoginId(OtpChannel channel, String value) {

    private static final Pattern MOBILE = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

    public static LoginId of(String mobile, String email) {
        if (email != null && !email.isBlank()) {
            String e = email.trim().toLowerCase(Locale.ROOT);
            if (e.length() > 120 || !EMAIL.matcher(e).matches()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Sahi email address likhein");
            }
            return new LoginId(OtpChannel.EMAIL, e);
        }
        if (mobile != null && !mobile.isBlank()) {
            String m = mobile.trim();
            if (!MOBILE.matcher(m).matches()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Sahi 10 digit ka mobile number likhein");
            }
            return new LoginId(OtpChannel.SMS, m);
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Email ya 10 digit mobile number likhein");
    }

    public boolean isEmail() {
        return channel == OtpChannel.EMAIL;
    }
}
