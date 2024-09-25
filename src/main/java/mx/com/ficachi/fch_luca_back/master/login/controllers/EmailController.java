package mx.com.ficachi.fch_luca_back.master.login.controllers;

import jakarta.mail.MessagingException;
import mx.com.ficachi.fch_luca_back.master.login.services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping ( "/fch-luca")
public class EmailController {
    
    @Autowired
    private EmailService emailService;

    /**
     * Este método confirma si un codigo de verificacion es igual al que se encuentra en la base de datos
     * @param correo Es el correo del usuario a validar
     * @param codigoAcceso Es el codigo que se ingresa para ser comparado con la base de datos
     * @return entrega '1' cuando el codigo de acceso coincide con el que está en la base de datos, y cuando no
     *      * es asi, entrega un '0'
     */
    @GetMapping( "/validation-code")
    public ResponseEntity compareCode(@RequestParam String correo, @RequestParam String codigoAcceso){
        if(emailService.codigoAccesoValido(correo,codigoAcceso)) {
            return ResponseEntity.ok().body(1);
        }else{
            return ResponseEntity.badRequest().body(0);
        }
    }
    @PutMapping("/forgot-password") // Envío de correo con archivos adjuntos
    public ResponseEntity<Object> sendMailWithTemplate(@RequestParam String destinatario) throws MessagingException {

        String status = emailService.sendMailWithTemplate(destinatario);

        if(status != null) {            
            Map<String, Object> body = new HashMap<>();
            body.put("token", status);
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * sdf
     * @param codigo djh
     * @param correo
     * @param password
     * @return
     */
//    @PutMapping("/reset-password") // Cambiar la contraseña
//    public ResponseEntity<Object> resetPassword(@RequestParam String codigo, @RequestParam String correo, @RequestParam String password){
//    	Integer status = emailService.resetPassword(codigo, correo, password);
//
//        if(status.equals(1)) {//La contraseña se guardó con éxito
//            return ResponseEntity.ok().build();
//        }else if(status.equals(2)) {//contraseña igual a la anterior
//        	Map<String, Object> bodyMap = new HashMap<>();
//        	bodyMap.put("error", "La contraseña es igual a la anterior");
//        	return ResponseEntity.badRequest().body(bodyMap);
//        }else {
//        	Map<String, Object> bodyMap = new HashMap<>();
//        	bodyMap.put("error", "La contraseña no se pudo guardar");
//        	return ResponseEntity.badRequest().body(bodyMap);
//        }
//    }
}
