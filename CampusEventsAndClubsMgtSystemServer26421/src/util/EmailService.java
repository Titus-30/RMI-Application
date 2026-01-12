package util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * Helper class to handle SMTP connection to Gmail.
 */
public class EmailService {

    // IMPORTANT: Replace with your actual App Password
    private static final String SENDER_EMAIL = "titusmucyo693@gmail.com";
    private static final String SENDER_PASSWORD = "sedq jofd zuka zzvl"; 

    public static void sendEmail(String toAddress, String subject, String messageContent) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        // props.put("mail.smtp.ssl.protocols", "TLSv1.2"); // Optional, sometimes needed

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toAddress));
            message.setSubject(subject);
            message.setText(messageContent);

            Transport.send(message);

            System.out.println("Email sent successfully to " + toAddress);

        } catch (MessagingException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
