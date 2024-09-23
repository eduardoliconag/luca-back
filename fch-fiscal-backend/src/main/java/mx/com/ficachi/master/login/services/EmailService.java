package mx.com.ficachi.master.login.services;

import jakarta.mail.MessagingException;

import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import mx.com.ficachi.master.login.models.entities.EmailDetails;

@Service
public interface EmailService {

    String sendMailWithTemplate(EmailDetails details, Context context) throws MessagingException;

    Integer resetPassword(String codigo, String correo, String password);
    
}
