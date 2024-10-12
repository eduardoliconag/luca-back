package mx.com.ficachi.fch_luca_back.master.login.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
     * @return '1' el usuario no existe '2'el codigo de acceso no es igual al de la base de datos '0' paso con exito
     * el codigo y se valido que es correcto
     */
    @GetMapping( "/validation-code")
    public ResponseEntity<?> compareCode(@RequestParam String correo, @RequestParam String codigoAcceso){
        Integer status = emailService.codigoAccesoValido(correo,codigoAcceso);
        Map <String, Object> body = new HashMap<>();
        if(  status == 0 ) {
            body.put("status",status);
            return ResponseEntity.ok().body(body);
        }else{
            body.put("status",status);
            return ResponseEntity.badRequest().body(body);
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

    /**
     * Permite obtener el nombre en base a un correo
     * @param request recibe el correo  y el token del usuario del cual se pretende obtener el nombre
     * @return regresa un String con el nombre del usuario si no returna un mensaje
     * "Alguno de los datos son incorrectos"
     */
   @GetMapping ( "/obtenerNombre" )
    public ResponseEntity <?> obtenerNombre ( @RequestBody String request ) throws JsonProcessingException {
       ObjectMapper objectMapper = new ObjectMapper();
       JsonNode objectMapperNode = objectMapper.readTree(request);
       Map<String, String> body = new HashMap<>();
       try {
           String correo = objectMapperNode.get("correo").asText();
           String token = objectMapperNode.get("token").asText();
           String nombre = emailService.obtenerNombreUsuario(correo, token);
           if (nombre != null) {
               body.put("nombre", nombre);
               return ResponseEntity.ok().body(body);
           }
           body.put("error", "Alguno de los datos son incorrectos");
           return ResponseEntity.badRequest().body(body);
       }catch (Exception e) {
           body.put("error", e.getMessage());
           return ResponseEntity.badRequest().body(body);
       }
   }
}
