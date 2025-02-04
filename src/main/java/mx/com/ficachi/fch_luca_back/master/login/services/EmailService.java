package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface EmailService {

    Integer codigoAccesoValido (String correo, String codigoAcceso);

    String sendMailWithTemplate(String destinatario) throws MessagingException;

    Integer resetPassword(String correo, String password);

    public Object obtenerDatosUsuario(String correo);

    Map<String, Object> cambiarContrasena(String currentPsw, String newPsw, String confPsw);

}