package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface EmailService {

    String codigoAccesoValido (String correo, String codigoAcceso);

    String sendMailWithTemplate(String destinatario) throws MessagingException;

    String sendMailNewUser(String destinatario, String psw) throws MessagingException;

    Integer resetPassword(String password);

    public Object obtenerDatosUsuario(String correo);

    Map<String, Object> cambiarContrasena(String currentPsw, String newPsw, String confPsw);

}