package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

@Service
public interface EmailService {

    Integer codigoAccesoValido (String correo, String codigoAcceso);

    String sendMailWithTemplate(String destinatario) throws MessagingException;

    Integer resetPassword(String correo, String password);

    public String obtenerNombreUsuario(String correo);
    
}
