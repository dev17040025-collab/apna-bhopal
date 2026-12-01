package com.apnabhopal.notification.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

/** Email provider with a fake JavaMailSender: no real email is sent. */
class EmailOtpProviderTest {

    private JavaMailSender fakeSender() {
        JavaMailSender sender = mock(JavaMailSender.class);
        when(sender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        return sender;
    }

    @Test
    void sendsHtmlEmailWithOtpButNotInSubject() throws Exception {
        JavaMailSender sender = fakeSender();
        EmailOtpProvider p = new EmailOtpProvider(sender, "noreply@apnabhopal.in", "Apna Bhopal", 5);

        p.send(OtpChannel.EMAIL, "ravi@example.com", "482913");

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());
        MimeMessage msg = captor.getValue();
        assertEquals("ravi@example.com", ((InternetAddress) msg.getAllRecipients()[0]).getAddress());
        assertFalse(msg.getSubject().contains("482913"));
        assertTrue(p.html("482913").contains("482913"));
        assertTrue(p.plainText("482913").contains("5 minute"));
    }

    @Test
    void onlySupportsEmail() {
        EmailOtpProvider p = new EmailOtpProvider(fakeSender(), "a@b.com", null, 5);
        assertTrue(p.supports(OtpChannel.EMAIL));
        assertFalse(p.supports(OtpChannel.SMS));
    }

    @Test
    void wrongPasswordIsNotRetried() {
        JavaMailSender sender = fakeSender();
        doThrow(new MailAuthenticationException("bad login")).when(sender).send(any(MimeMessage.class));
        EmailOtpProvider p = new EmailOtpProvider(sender, "a@b.com", "x", 5);
        OtpDeliveryException e = assertThrows(OtpDeliveryException.class,
                () -> p.send(OtpChannel.EMAIL, "ravi@example.com", "123456"));
        assertFalse(e.isRetryable());
    }

    @Test
    void serverDownIsRetryable() {
        JavaMailSender sender = fakeSender();
        doThrow(new MailSendException("connection refused")).when(sender).send(any(MimeMessage.class));
        EmailOtpProvider p = new EmailOtpProvider(sender, "a@b.com", "x", 5);
        OtpDeliveryException e = assertThrows(OtpDeliveryException.class,
                () -> p.send(OtpChannel.EMAIL, "ravi@example.com", "123456"));
        assertTrue(e.isRetryable());
    }

    @Test
    void missingSenderAddressFailsFast() {
        assertThrows(IllegalStateException.class, () -> new EmailOtpProvider(fakeSender(), "", "x", 5));
    }
}
