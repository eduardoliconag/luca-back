package mx.com.ficachi.fch_luca_back.master.login.controllers;

import jakarta.mail.MessagingException;
import mx.com.ficachi.fch_luca_back.master.login.entities.EmailDetails;
import mx.com.ficachi.fch_luca_back.master.login.services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class EmailController {
    
    @Autowired
    private EmailService emailService;
 
    @PutMapping("/fch-luca/forgot-password") // Envío de correo con archivos adjuntos
    public ResponseEntity<Object> sendMailWithTemplate(@RequestParam String destinatario) throws MessagingException {

        String status = emailService.sendMailWithTemplate(destinatario);

        if(status != null) {            
            Map<String, Object> body = new HashMap<>();
            body.put("token", status);
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/fch-luca/reset-password") // Cambiar la contraseña
    public ResponseEntity<Object> resetPassword(@RequestParam String codigo, @RequestParam String correo, @RequestParam String password){
    	Integer status = emailService.resetPassword(codigo, correo, password);

        if(status.equals(1)) {
            return ResponseEntity.ok().build();
        }else if(status.equals(2)) {
        	Map<String, Object> bodyMap = new HashMap<>();
        	bodyMap.put("error", "La contraseña es igual a la anterior");
        	return ResponseEntity.badRequest().body(bodyMap);
        }else {
        	Map<String, Object> bodyMap = new HashMap<>();
        	bodyMap.put("error", "La contraseña no se pudo guardar");
        	return ResponseEntity.badRequest().body(bodyMap);
        }
    }
}
