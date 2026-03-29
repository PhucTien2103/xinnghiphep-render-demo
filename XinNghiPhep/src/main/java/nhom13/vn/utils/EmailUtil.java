package nhom13.vn.utils;

import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import nhom13.vn.config.EnvConfig;

public class EmailUtil {

    public static boolean sendEmail(String toEmail, String newPassword) {

        final String fromEmail = EnvConfig.get("MAIL_FROM", "");
        final String appPassword = EnvConfig.get("MAIL_APP_PASSWORD", "");

        if (fromEmail.isBlank() || appPassword.isBlank()) {
            System.err.println("Missing MAIL_FROM or MAIL_APP_PASSWORD environment variable.");
            return false;
        }

        Properties props = new Properties();

        props.put("mail.smtp.host", EnvConfig.get("MAIL_SMTP_HOST", "smtp.gmail.com"));
        props.put("mail.smtp.port", EnvConfig.get("MAIL_SMTP_PORT", "587"));
        props.put("mail.smtp.auth", EnvConfig.get("MAIL_SMTP_AUTH", "true"));
        props.put("mail.smtp.starttls.enable", EnvConfig.get("MAIL_SMTP_STARTTLS", "true"));

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(fromEmail, appPassword);
                    }
                });

        try {

            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress(fromEmail));

            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(toEmail));

            message.setSubject("Reset Password");

            message.setText("Your new password is: " + newPassword);

            Transport.send(message);

            return true;

        } catch (Exception e) {

            e.printStackTrace();
            return false;

        }
    }
}
