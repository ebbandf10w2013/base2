package com.lealea.mdr.mdr_backend.util.mailSend;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Service
public class MailSendService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${FROM_MAIL_NAME}")
    private String FROM_MAIL_NAME;

    @Value("${FROM_MAIL_ADDRESS}")
    private String FROM_MAIL_ADDRESS;

    @Async ("mail_pool")
    public void mimeMessageHtmlSender(String subject, String htmlContent, String receiverEmail) throws Exception {

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setFrom(new InternetAddress(FROM_MAIL_ADDRESS, FROM_MAIL_NAME, "UTF-8"));
        helper.setTo(receiverEmail);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        mailSender.send(mimeMessage);
    }
}
