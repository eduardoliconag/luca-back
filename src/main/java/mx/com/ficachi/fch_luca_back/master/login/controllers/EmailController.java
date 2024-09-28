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
    public ResponseEntity<?> compareCode(@RequestParam String correo, @RequestParam String codigoAcceso){
        if(emailService.codigoAccesoValido(correo,codigoAcceso)) {
            return ResponseEntity.ok().body(1);
        }else{
            return ResponseEntity.badRequest().body(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Envia un codigo de validación al correo que se ingresa
     * @param destinatario El correo al usuario que se le enviara el codigo de validacion
     * @return Entrega el codigo de validacion que le hizo llegar al usuario por correo
     * @throws MessagingException
     */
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
     * compara una contraseña con la base de datos
     * @param correo recibe el correo del usuario donde buscar la contraseña en la base de datos
     * @param password pasa la contraseña recien ingresada
     * @return si es igual a ' 1 ' el correo encuentra un usuario,
     * si es igual a ' 2 '  la contraseña es igual a la anterior,
     * si es igual a ' 3 ' la contraseña no coincide con el patron y
     * si es igual a ' 0 ' la contraseña es valida
     */
   @PutMapping("/reset-password") // Cambiar la contraseña
   public ResponseEntity<Integer> resetPassword(@RequestParam String correo, @RequestParam String password){
    Integer status = emailService.resetPassword(correo, password);
    Map<String, Object> bodyMap = new HashMap<>();
    switch ( status ){
        case 1:
            return ResponseEntity.badRequest().body(status);
        case 2:
            return ResponseEntity.badRequest().body(status);
        case 3:
            return ResponseEntity.badRequest().body(status);
        case 0:
            return ResponseEntity.ok().body(status);
        default:
            return ResponseEntity.badRequest().build();
    }
   }
}
