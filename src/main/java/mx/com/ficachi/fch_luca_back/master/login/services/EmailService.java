package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import mx.com.ficachi.fch_luca_back.master.login.entities.EmailDetails;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

@Service
public interface EmailService {

    Integer codigoAccesoValido (String correo, String codigoAcceso);

    String sendMailWithTemplate(String destinatario) throws MessagingException;

    Integer resetPassword(String correo, String password);

    String obtenerNombreUsuario (String correo, String tokeno );
    
}
