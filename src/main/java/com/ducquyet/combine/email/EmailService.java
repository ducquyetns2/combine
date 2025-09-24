package com.ducquyet.combine.email;

import com.ducquyet.combine.user.User;
import jakarta.mail.MessagingException;

import java.io.File;
import java.util.Map;

public interface EmailService {
    void sendPlainText(String to,String token) throws MessagingException;
    void sendEmbeddedFile(String to, String token, File file) throws MessagingException;
    void sendAttachmentFile(String to, String token, File file) throws MessagingException;

    void sendHtml(String to,String token,EmailTemplateEnum emailTemplateEnum) throws MessagingException;
    void sendHtmlWithEmbeddedFile(String to, String token, User user,File file,EmailTemplateEnum emailTemplateEnum) throws MessagingException;
}
