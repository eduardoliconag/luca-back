package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface EmailService {

    Map<String, Object> codigoAccesoValido (String correo, String codigoAcceso);

    int sendMailWithTemplate(String destinatario) throws MessagingException;

    String sendMailNewUser(String destinatario, String psw) throws MessagingException;

    Integer resetPassword(String password);

    Map<String, Object> obtenerDatosUsuario(String correo);

    Map<String, Object> cambiarContrasena(String currentPsw, String newPsw, String confPsw);

}