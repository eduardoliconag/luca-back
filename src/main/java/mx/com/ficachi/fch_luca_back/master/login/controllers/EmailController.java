package mx.com.ficachi.fch_luca_back.master.login.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import mx.com.ficachi.fch_luca_back.master.login.services.EmailService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping ( "/fch-luca/s-validation")
public class EmailController {
    
    @Autowired
    private EmailService emailService;

    /**
     * Este método confirma si un codigo de verificacion es igual al que se encuentra en la base de datos
     * @param correo Es el correo del usuario a validar.
     * @param codigoAcceso Es el codigo que se ingresa para ser comparado con la base de datos.
     */
    @PostMapping( "/validation-code")
    public ResponseEntity<?> compareCode(@RequestParam String correo, @RequestParam String codigoAcceso){
        Map <String, Object> body = new HashMap<>();
        String status;

        if(correo.isBlank() || codigoAcceso.isBlank()){
            status = "1";
        } else {
            status = emailService.codigoAccesoValido(correo,codigoAcceso);
        }

        if(status.length() > 1) {
            body.put("TokenRecuperacion", status);
            return ResponseEntity.ok().body(body);
        }else{
            body.put("Estatus", status);
            return ResponseEntity.badRequest().body(body);
        }
    }

    /**
     * Envia un codigo de validación al correo que se ingresa
     * @param destinatario El correo al usuario que se le enviara el codigo de validacion
     * @return Entrega el codigo de validacion que le hizo llegar al usuario por correo
     * @throws MessagingException
     */
    @PostMapping("/forgot-password") // Envío de correo con archivos adjuntos
    public ResponseEntity<?> sendMailWithTemplate(@RequestParam String destinatario) throws MessagingException {
        Map<String, Object> body = new HashMap<>();
        String status = emailService.sendMailWithTemplate(destinatario);

        if(status.equals("0")) {
            body.put("Estatus", status);
            return ResponseEntity.ok().body(body);
        }
        body.put("Estatus", status);
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Compara una contraseña con la base de datos
     * @param password pasa la contraseña recien ingresada
     * @return si es igual a ' 1 ' el correo encuentra un usuario,
     * si es igual a ' 2 '  la contraseña es igual a la anterior,
     * si es igual a ' 3 ' la contraseña no coincide con el patron y
     * si es igual a ' 0 ' la contraseña es valida
     */
   @PostMapping("/reset-password") // Cambiar la contraseña
   public ResponseEntity<?> resetPassword(@RequestParam String password){
        Integer status = emailService.resetPassword(password);
        Map<String, Object> body = new HashMap<>();

        if (status == 0) {
           body.put("Estatus", status);
           return ResponseEntity.ok().body(body);
        }
        body.put("Estatus", status);
        return ResponseEntity.badRequest().body(body);
   }

    /**
     * Permite obtener el nombre en base a un correo
     * @return Sí existe el usuario retorna su nombre, sino retorna un número de error.
     */
   @GetMapping( "/obtenerNombre" )
    public ResponseEntity <?> obtenerNombre () throws JsonProcessingException {
       Map<String, Object> body = new HashMap<>();

       try {
           String correo = TenantContext.getCurrentUser();
           HashMap usuario = (HashMap) emailService.obtenerDatosUsuario(correo);
           if (usuario.get("Estado").equals(0)) {
               body.put("nombre", usuario.get("nombre"));
               body.put("idCliente", usuario.get("idCliente"));

               return ResponseEntity.ok().body(body);
           }
           body.put("Estado", 4);
           return ResponseEntity.badRequest().body(body);
       }catch (Exception e) {
           body.put("error", e.getMessage());
           return ResponseEntity.badRequest().body(body);
       }
   }
}