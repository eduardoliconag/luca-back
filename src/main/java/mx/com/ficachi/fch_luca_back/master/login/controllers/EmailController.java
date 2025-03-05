package mx.com.ficachi.fch_luca_back.master.login.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import mx.com.ficachi.fch_luca_back.master.login.services.EmailService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping ( "/fch-luca/s-validation")
public class EmailController {

    Logger logger = Logger.getLogger(EmailController.class.getName());

    @Autowired
    private EmailService emailService;

    /**
     * Este método confirma si un codigo de verificacion es igual al que se encuentra en la base de datos
     */
    @PostMapping( "/validation-code")
    public ResponseEntity<?> compareCode(@RequestBody String request){
        try {
            JSONObject json = new JSONObject(request);
            String correo = json.optString("correo", "");
            String codigoAcceso = json.optString("codigoAcceso", "");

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
        } catch (JSONException e) {
            logger.log(Level.SEVERE, "Error de JSON en la petición: " + e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("Mensaje", "Formato de JSON inválido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error inesperado: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("Mensaje", "Error interno del servidor."));
        }
    }

    /**
     * Envia un codigo de validación al correo que se ingresa
     * @return Entrega el codigo de validacion que le hizo llegar al usuario por correo
     * @throws MessagingException
     */
    @PostMapping("/forgot-password") // Envío de correo con archivos adjuntos
    public ResponseEntity<?> sendMailWithTemplate(@RequestBody String request) throws MessagingException {
        try {

            JSONObject json = new JSONObject(request);
            String destinatario = json.optString("destinatario", "");
            Map<String, Object> body = new HashMap<>();
            String status = emailService.sendMailWithTemplate(destinatario);

            if(status.equals("0")) {
                body.put("Estatus", status);
                return ResponseEntity.ok().body(body);
            }
            body.put("Estatus", status);
            return ResponseEntity.badRequest().body(body);
        } catch (JSONException e) {
            logger.log(Level.SEVERE, "Error de JSON en la petición: " + e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("Mensaje", "Formato de JSON inválido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error inesperado: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("Mensaje", "Error interno del servidor."));
        }
    }

    /**
     * Compara una contraseña con la base de datos
     * @return si es igual a ' 1 ' el correo encuentra un usuario,
     * si es igual a ' 2 '  la contraseña es igual a la anterior,
     * si es igual a ' 3 ' la contraseña no coincide con el patron y
     * si es igual a ' 0 ' la contraseña es valida
     */
   @PostMapping("/reset-password") // Cambiar la contraseña
   public ResponseEntity<?> resetPassword(@RequestBody String request){
       try {
           JSONObject json = new JSONObject(request);
           String password = json.optString("password", "");
            Integer status = emailService.resetPassword(password);
            Map<String, Object> body = new HashMap<>();

            if (status == 0) {
               body.put("Estatus", status);
               return ResponseEntity.ok().body(body);
            }
            body.put("Estatus", status);
            return ResponseEntity.badRequest().body(body);
       } catch (JSONException e) {
           logger.log(Level.SEVERE, "Error de JSON en la petición: " + e.getMessage(), e);
           return ResponseEntity.badRequest()
                   .body(Collections.singletonMap("Mensaje", "Formato de JSON inválido."));
       } catch (Exception e) {
           logger.log(Level.SEVERE, "Error inesperado: " + e.getMessage(), e);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                   .body(Collections.singletonMap("Mensaje", "Error interno del servidor."));
       }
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