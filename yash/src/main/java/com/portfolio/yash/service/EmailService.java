package com.portfolio.yash.service;

import com.portfolio.yash.entity.ContactMessage;

import jakarta.mail.internet.MimeMessage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String adminEmail;

    public void sendContactEmails(ContactMessage contact) {

        sendAdminNotification(contact);

        sendVisitorAcknowledgement(contact);
    }

    // Email 1: Notification to Admin
    private void sendAdminNotification(ContactMessage contact) {

        try {

            MimeMessage mimeMessage = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(adminEmail);

            helper.setTo(adminEmail);

            helper.setReplyTo(contact.getEmail());

            helper.setSubject(
                    "New Portfolio Contact - " + contact.getName()
            );

            String html = """
                    <div style="font-family:Arial,sans-serif;
                                padding:20px;color:#333;">

                        <h2>New Portfolio Enquiry</h2>

                        <p>You have received a new message through your portfolio.</p>

                        <hr/>

                        <p><b>Name:</b> %s</p>

                        <p><b>Email:</b> %s</p>

                        <p><b>Message:</b></p>

                        <p>%s</p>

                        <hr/>

                        <p>You can directly reply to this email
                           to contact the visitor.</p>

                        <br/>

                        <b>Portfolio Notification System</b>

                    </div>
                    """.formatted(
                    escapeHtml(contact.getName()),
                    escapeHtml(contact.getEmail()),
                    escapeHtml(contact.getMessage())
            );

            helper.setText(html, true);

            mailSender.send(mimeMessage);

            log.info("Admin notification email sent successfully.");

        } catch (Exception e) {

            log.error("Failed to send admin notification email.", e);
        }
    }

    // Email 2: Acknowledgement to Visitor
    private void sendVisitorAcknowledgement(ContactMessage contact) {

        try {

            MimeMessage mimeMessage = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(adminEmail);

            helper.setTo(contact.getEmail());

            helper.setReplyTo(adminEmail);

            helper.setSubject("Thank You for Connecting with Me!😊");

            String html = """
                    <div style="font-family:Arial,sans-serif;
                                max-width:600px;
                                margin:auto;
                                padding:25px;
                                color:#333;">

                        <h2>Thank You for Connecting and reaching out through my portfolio.</h2>

                        <p>Hello %s,</p>

                        <p>
                            This is an automated acknowledgement confirming
                            that I have successfully received your message.
                        </p>

                        <p>
                            If you would like to discuss your enquiry further,
                            you can directly reply to this email.
                        </p>

                        <p>
                            I will get back to you as soon as possible.
                        </p>

                        <br/>

                        <p>Best Regards,</p>

                        <h3>Yashkumar Motilal Gupta</h3>

                        <p>Java Full Stack Developer</p>

                        <hr/>

                        <small>
                            This is an automated acknowledgement
                            of your portfolio enquiry.
                        </small>

                    </div>
                    """.formatted(escapeHtml(contact.getName()));

            helper.setText(html, true);

            mailSender.send(mimeMessage);

            log.info("Visitor acknowledgement sent successfully.");

        } catch (Exception e) {

            log.error("Failed to send visitor acknowledgement.", e);
        }
    }

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
                .replace("\n", "<br/>");
    }
}