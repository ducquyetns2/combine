package com.ducquyet.combine.email.impl;

import com.ducquyet.combine.email.EmailService;
import com.ducquyet.combine.email.EmailTemplateEnum;
import com.ducquyet.combine.user.User;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.BodyPart;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    @Value("${spring.mail.username}")
    private String from;
    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    @Async
    @Override
    public void sendPlainText(String to, String token) {
        var message = new SimpleMailMessage();
        message.setSubject(EmailTemplateEnum.ACTIVATION_ACCOUNT.getDescription());
        message.setFrom(from);
        message.setTo(to);
        message.setText(token);
        javaMailSender.send(message);
    }

    @Override
    @Async
    public void sendEmbeddedFile(String to, String token, File file) throws MessagingException {
        FileSystemResource image = new FileSystemResource(file);
        var mineMessage = javaMailSender.createMimeMessage();
        var helper = new MimeMessageHelper(mineMessage, true, "UTF-8");
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(EmailTemplateEnum.ACTIVATION_ACCOUNT.getDescription());
        helper.setText(token);
        helper.addInline(this.getContentId(image.getFilename()), image);
        javaMailSender.send(mineMessage);
    }

    @Override
    @Async
    public void sendAttachmentFile(String to, String token, File file) throws MessagingException {
        FileSystemResource image = new FileSystemResource(file);
        var mineMessage = javaMailSender.createMimeMessage();
        var helper = new MimeMessageHelper(mineMessage, true, "UTF-8");
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(EmailTemplateEnum.ACTIVATION_ACCOUNT.getDescription());
        helper.setText(token);
        helper.addAttachment(Objects.requireNonNull(image.getFilename()), image);
        javaMailSender.send(mineMessage);
    }

    @Override
    @Async
    public void sendHtml(String to, String token, EmailTemplateEnum emailTemplateEnum) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("activation_code", token);
        Context context = new Context();
        context.setVariables(variables);
        var template = templateEngine.process(emailTemplateEnum.getHtmlName(), context);
        MimeMessage message = javaMailSender.createMimeMessage();
        var messageHelper = new MimeMessageHelper(message);
        messageHelper.setFrom(from);
        messageHelper.setTo(to);
        messageHelper.setSubject(emailTemplateEnum.getDescription());
        messageHelper.setText(template, true);
        javaMailSender.send(message);
    }

    @Async
    public void sendHtmlWithEmbeddedFile(String to, String token, User user,File file, EmailTemplateEnum emailTemplateEnum) throws MessagingException {
        var mineMessage = javaMailSender.createMimeMessage();
        Map<String, Object> variables = new HashMap<>();
        variables.put("username", user.getUsername());
        variables.put("activation_code", token);
        Context context = new Context();
        context.setVariables(variables);
        var template = templateEngine.process(emailTemplateEnum.getHtmlName(), context);
        // create image resource
        DataSource dataSource = new FileDataSource(file);
        // add information
        var mineMessageHelper = new MimeMessageHelper(mineMessage);
        mineMessageHelper.setFrom(from);
        mineMessageHelper.setTo(to);
        mineMessageHelper.setSubject(emailTemplateEnum.getDescription());
        MimeMultipart multipart = new MimeMultipart("related");
        // Add html email Body
        MimeBodyPart messageBodyPart = new MimeBodyPart();
        messageBodyPart.setContent(template, "text/html");
        multipart.addBodyPart(messageBodyPart);
        // Add images to html email body
        var imageBodyPart = new MimeBodyPart();
        imageBodyPart.setDataHandler(new DataHandler(dataSource));
        imageBodyPart.setHeader("Content-ID","<image>");
        multipart.addBodyPart(imageBodyPart);
        // Add multiPath to message
        mineMessage.setContent(multipart);
        javaMailSender.send(mineMessage);
    }

    private String getContentId(String filename) {
        return "<" + filename + ">";
    }
}
