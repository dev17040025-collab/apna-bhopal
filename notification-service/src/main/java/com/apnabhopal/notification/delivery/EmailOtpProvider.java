package com.apnabhopal.notification.delivery;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

/**
 * FREE OTP delivery by email through any SMTP server (Gmail App Password: ~500 mails/day,
 * Brevo free plan: 300/day). Sends a small HTML email. The OTP never goes into the subject line.
 */
public class EmailOtpProvider implements OtpDeliveryProvider {

    private final JavaMailSender mailSender;
    private final String from;
    private final String fromName;
    private final int expiryMinutes;

    public EmailOtpProvider(JavaMailSender mailSender, String from, String fromName, int expiryMinutes) {
        if (mailSender == null) {
            throw new IllegalStateException("OTP_PROVIDER=email ke liye spring.mail.* (MAIL_HOST) set karein");
        }
        if (from == null || from.isBlank()) {
            throw new IllegalStateException("OTP_PROVIDER=email ke liye MAIL_USERNAME aur MAIL_PASSWORD (ya MAIL_FROM) set karein");
        }
        this.mailSender = mailSender;
        this.from = from;
        this.fromName = fromName == null || fromName.isBlank() ? "Apna Bhopal" : fromName;
        this.expiryMinutes = expiryMinutes;
    }

    @Override
    public String name() {
        return "email";
    }

    @Override
    public boolean supports(OtpChannel channel) {
        return channel == OtpChannel.EMAIL;
    }

    @Override
    public void send(OtpChannel channel, String destination, String otp) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8"); // multipart: plain text + HTML
            helper.setFrom(from, fromName);
            helper.setTo(destination);
            helper.setSubject("Your Apna Bhopal login code");
            helper.setText(plainText(otp), html(otp));
            mailSender.send(msg);
        } catch (MailAuthenticationException e) {
            throw new OtpDeliveryException("Email login fail (MAIL_USERNAME / App Password check karein)", false, e);
        } catch (MailParseException | MailPreparationException e) {
            throw new OtpDeliveryException("Email address ya message galat hai", false, e);
        } catch (MailException e) {
            throw new OtpDeliveryException("Email server se connect nahi ho paya", true, e);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new OtpDeliveryException("Email banane mein dikkat", false, e);
        }
    }

    String plainText(String otp) {
        return "Apna Bhopal login code: " + otp + "\n\nYe code " + expiryMinutes + " minute tak valid hai. "
                + "Ise kisi ke saath share na karein.\nAgar aapne login nahi kiya, to is email ko ignore karein.";
    }

    String html(String otp) {
        return """
            <!DOCTYPE html>
            <html><body style="margin:0;padding:0;background:#f4f6fb;font-family:Segoe UI,Arial,sans-serif">
              <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="padding:24px 12px">
                <tr><td align="center">
                  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0"
                         style="max-width:440px;background:#ffffff;border-radius:14px;overflow:hidden;box-shadow:0 4px 18px rgba(15,42,92,.10)">
                    <tr><td style="background:#0f2a5c;padding:18px 24px;color:#ffffff;font-size:20px;font-weight:800">
                      Apna <span style="color:#f47b20">Bhopal</span>
                    </td></tr>
                    <tr><td style="padding:26px 24px 8px;color:#14233f;font-size:15px">
                      Aapka login code:
                    </td></tr>
                    <tr><td align="center" style="padding:6px 24px 18px">
                      <div style="display:inline-block;letter-spacing:10px;font-size:32px;font-weight:800;color:#0f2a5c;
                                  background:#eef3ff;border:1px dashed #1257c9;border-radius:10px;padding:12px 18px 12px 28px">%s</div>
                    </td></tr>
                    <tr><td style="padding:0 24px 22px;color:#4a5570;font-size:13px;line-height:1.6">
                      Ye code <b>%d minute</b> tak valid hai. Ise kisi ke saath share na karein &mdash;
                      Apna Bhopal team kabhi aapse OTP nahi maangti.<br>
                      Agar aapne login nahi kiya, to is email ko ignore karein.
                    </td></tr>
                  </table>
                </td></tr>
              </table>
            </body></html>
            """.formatted(otp, expiryMinutes);
    }
}
