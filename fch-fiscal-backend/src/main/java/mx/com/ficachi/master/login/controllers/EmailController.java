package mx.com.ficachi.master.login.controllers;

import jakarta.mail.MessagingException;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.Context;

import mx.com.ficachi.master.login.models.entities.EmailDetails;
import mx.com.ficachi.master.login.services.EmailService;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class EmailController {
    
    @Autowired
    private EmailService emailService;
 
    @PostMapping("/fch-fiscal/forgot-password") // Envío de correo con archivos adjuntos
    public ResponseEntity<Object> sendMailWithTemplate(@RequestBody EmailDetails details) throws MessagingException {
        Context context = new Context();
        String status = emailService.sendMailWithTemplate(details, context); 

        if(status != null) {            
            Map<String, Object> body = new HashMap<>();
            body.put("token", status);
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/fch-fiscal/reset-password") // Cambiar la contraseña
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
