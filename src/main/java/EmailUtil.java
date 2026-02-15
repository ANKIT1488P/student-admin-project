import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class EmailUtil {

    // Added 'throws Exception' so errors are reported to the Servlet
    public static void sendEmail(String to, String subject, String text) throws Exception {

        final String fromEmail = "ankit1488p@gmail.com";
        // 🚨 UPDATE THIS WITH YOUR NEW GENERATED APP PASSWORD
        final String password = "pnzypsytjeyipkei"; 

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);
            }
        });

        // No try-catch here! We want the error to bubble up.
        Message msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(fromEmail));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        msg.setSubject(subject);
        msg.setText(text);

        Transport.send(msg);
        System.out.println("🔥 EMAIL SENT SUCCESS to " + to);
    }
}