package com.inventory.util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * MailSender - util para enviar correos via SMTP (Gmail).
 * Cambia USER y PASS a tu cuenta / app-password.
 */
public class MailSender {
    private static final String USER = "your-email@gmail.com";
    private static final String PASS = "your-app-password";

    public static void sendEmail(String to, String subject, String body) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth","true");
        props.put("mail.smtp.starttls.enable","true");
        props.put("mail.smtp.host","smtp.gmail.com");
        props.put("mail.smtp.port","587");

        Session session = Session.getInstance(props, new Authenticator() {
           protected PasswordAuthentication getPasswordAuthentication() {
               return new PasswordAuthentication(USER, PASS);
           }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(USER));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setText(body);

        Transport.send(message);
    }
}
