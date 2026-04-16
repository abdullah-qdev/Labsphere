package labsphere.service;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.File;
import java.io.FileWriter;
import java.util.Properties;

public class EmailService {

    // =========================================================================
    // REAL SMTP CONFIGURATION (Fill these to enable real emails)
    // =========================================================================
    
    // For GMAIL: Use "smtp.gmail.com" and port "587"
    // For BREVO: Use "smtp-relay.brevo.com" and port "587"
    private static final String SMTP_HOST = "smtp.gmail.com"; 
    private static final String SMTP_PORT = "587";
    
    // YOUR EMAIL ADDRESS
    private static final String USERNAME = "essent.coreconnect@gmail.com"; 
    
    // YOUR APP PASSWORD (NOT your regular login password)
    // Get Gmail App Password here: https://myaccount.google.com/apppasswords
    private static final String APP_PASSWORD = "Essent@2026"; 
    
    // SET TO 'false' TO START SENDING REAL EMAILS
    private static final boolean MOCK_MODE = false; 
    // =========================================================================
    public static boolean sendBookingConfirmation(String toEmail, String patientName, String testName, int sampleId) {
        if (toEmail == null || toEmail.trim().isEmpty()) {
            System.err.println("[EmailService] No email provided. Skipping email delivery.");
            return false;
        }

        String subject = "LabSphere - Test Booking Confirmation (ID: " + sampleId + ")";
        String body = "Dear " + patientName + ",\n\n"
                    + "Your home collection booking for the following test has been confirmed:\n"
                    + "Test: " + testName + "\n"
                    + "Sample Tracking ID: " + sampleId + "\n"
                    + "Status: Pending Collection\n\n"
                    + "Our phlebotomist will contact you shortly. You can track this sample live in your LabSphere Customer Portal.\n\n"
                    + "Thank you for choosing LabSphere!";

        if (MOCK_MODE) {
            return mockSendEmail(toEmail, subject, body);
        } else {
            return executeJavaMailSender(toEmail, subject, body);
        }
    }

    public static boolean sendResultNotification(String toEmail, String patientName, String testName, double value, boolean isAbnormal) {
        if (toEmail == null || toEmail.trim().isEmpty()) {
            System.err.println("[EmailService] No email provided. Skipping result delivery.");
            return false;
        }

        String subject = "LabSphere - Your Test Results are Ready (" + testName + ")";
        String urgency = isAbnormal ? "[Action Required] Your results show abnormal values." : "Your results are within the normal range.";
        
        String body = "Dear " + patientName + ",\n\n"
                    + "Your diagnostic results for the following test are now available to view:\n"
                    + "Test: " + testName + "\n"
                    + "Result Value: " + value + "\n"
                    + "Status: " + (isAbnormal ? "ABNORMAL" : "NORMAL") + "\n\n"
                    + urgency + "\n\n"
                    + "Please log in to the LabSphere Customer Portal to download your full PDF report.\n"
                    + "We recommend consulting with your physician to discuss these findings.\n\n"
                    + "Best Regards,\n"
                    + "The LabSphere Clinical Team";

        if (MOCK_MODE) {
            return mockSendEmail(toEmail, subject, body);
        } else {
            return executeJavaMailSender(toEmail, subject, body);
        }
    }
    
    private static boolean executeJavaMailSender(String toEmail, String subject, String body) {
        Properties prop = new Properties();
        prop.put("mail.smtp.host", SMTP_HOST);
        prop.put("mail.smtp.port", SMTP_PORT);
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true"); //TLS
        
        Session session = Session.getInstance(prop,
            new javax.mail.Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(USERNAME, APP_PASSWORD);
                }
            });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            System.out.println("[EmailService] Real email dispatched successfully to " + toEmail);
            return true;

        } catch (MessagingException e) {
            System.err.println("[EmailService] Failed to send email via SMTP: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private static boolean mockSendEmail(String toEmail, String subject, String body) {
        System.out.println("\n--- [EMAIL MOCK START: " + toEmail + "] ---");
        System.out.println("Subject: " + subject);
        System.out.println("\n" + body);
        System.out.println("--- [EMAIL MOCK END] ---\n");
        return true;
    }
}
