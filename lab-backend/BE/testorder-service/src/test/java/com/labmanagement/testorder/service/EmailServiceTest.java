package com.labmanagement.testorder.service;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(emailService, "senderEmail", "noreply@test.com");
    }

    @Test
    void testSendEmail_Success() throws Exception {
        MimeMessage fakeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(fakeMessage);

        assertDoesNotThrow(() -> emailService.sendEmailWithAttachment(
                "a@b.com",
                "Subject",
                "Body",
                "DATA".getBytes(),
                "file.pdf"
        ));

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        MimeMessage sent = captor.getValue();
        assertNotNull(sent);

        // check sender email
        try {
            assertEquals("noreply@test.com", sent.getFrom()[0].toString());
        } catch (jakarta.mail.MessagingException e) {
            fail("MessagingException thrown: " + e.getMessage());
        }
    }

    @Test
    void testSendEmail_Fail() throws Exception {
        MimeMessage fakeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(fakeMessage);

        // Throw MailSendException
        doThrow(new MailSendException("SMTP ERROR"))
                .when(mailSender)
                .send(any(MimeMessage.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                emailService.sendEmailWithAttachment(
                        "x@y.com",
                        "SUB",
                        "BODY",
                        "DATA".getBytes(),
                        "file.pdf"
                )
        );

        assertEquals("SMTP ERROR", ex.getMessage());
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }
}
