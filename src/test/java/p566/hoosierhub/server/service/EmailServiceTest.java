package p566.hoosierhub.server.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import p566.hoosierhub.server.service.auth.EmailService;

class EmailServiceTest {

  private EmailService emailService;
  private JavaMailSender mailSender;

  @BeforeEach
  void setUp() {
    mailSender = mock(JavaMailSender.class);
    emailService = new EmailService(mailSender);
  }

  @Test
  void sendEmailWithValidData() {
    doNothing().when(mailSender).send(any(SimpleMailMessage.class));

    emailService.sendEmail("test@example.com", "Subject", "Email body");

    verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
  }

  @Test
  void sendEmailWithNullRecipient() {
    assertThrows(
        IllegalArgumentException.class,
        () -> emailService.sendEmail(null, "Subject", "Email body"));
  }

  @Test
  void sendEmailWithEmptySubject() {
    doNothing().when(mailSender).send(any(SimpleMailMessage.class));

    emailService.sendEmail("test@example.com", "", "Email body");

    verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
  }

  @Test
  void sendEmailWithEmptyBody() {
    doNothing().when(mailSender).send(any(SimpleMailMessage.class));

    emailService.sendEmail("test@example.com", "Subject", "");

    verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
  }
}
