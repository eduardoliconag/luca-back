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

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping ( "/fch-luca/s-validation")
public class EmailController {

    Logger logger = Logger.getLogger(EmailController.class.getName());

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Este método confirma si un codigo de verificacion es igual al que se encuentra en la base de datos
     */
    @PostMapping( "/validation-code")
    public ResponseEntity<?> compareCode(@RequestBody String request){
        try {
            JSONObject json = new JSONObject(request);
            String correo = json.optString(CADENA_CORREO, CARACTER_VACIO);
            String codigoAcceso = json.optString(USUARIOGENERAL_CODIGOACCESO, CARACTER_VACIO);
            Map <String, Object> body;

            if(correo.isBlank() || codigoAcceso.isBlank()){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_VACIO));
            } else {
                body = emailService.codigoAccesoValido(correo,codigoAcceso);
            }

            if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
                return ResponseEntity.ok().body(body);
            } else {
                return ResponseEntity.badRequest().body(body);
            }
        } catch (JSONException e) {
            logger.log(Level.SEVERE, "Error de JSON en la petición: " + e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(KEY_MENSAJE, "Formato de JSON inválido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error inesperado: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap(KEY_MENSAJE, "Error interno del servidor."));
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
            String destinatario = json.optString(CADENA_DESTINATARIO, CARACTER_VACIO);
            Map<String, Object> body = new HashMap<>();
            int status = emailService.sendMailWithTemplate(destinatario);

            if(status == CODIGO_EXITO) {
                body.put(KEY_ESTATUS, status);
                return ResponseEntity.ok().body(body);
            }
            body.put(KEY_ESTATUS, status);
            return ResponseEntity.badRequest().body(body);
        } catch (JSONException e) {
            logger.log(Level.SEVERE, "Error de JSON en la petición: " + e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(KEY_MENSAJE, "Formato de JSON inválido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error inesperado: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap(KEY_MENSAJE, "Error interno del servidor."));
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
           String password = json.optString(USUARIOGENERAL_PASSWORD, CARACTER_VACIO);
            Integer status = emailService.resetPassword(password);
            Map<String, Object> body = new HashMap<>();

           body.put(KEY_ESTATUS, status);

            if (status == CODIGO_EXITO) {
               return ResponseEntity.ok().body(body);
            }

            return ResponseEntity.badRequest().body(body);
       } catch (JSONException e) {
           logger.log(Level.SEVERE, "Error de JSON en la petición: " + e.getMessage(), e);
           return ResponseEntity.badRequest()
                   .body(Collections.singletonMap(KEY_MENSAJE, "Formato de JSON inválido."));
       } catch (Exception e) {
           logger.log(Level.SEVERE, "Error inesperado: " + e.getMessage(), e);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                   .body(Collections.singletonMap(KEY_MENSAJE, "Error interno del servidor."));
       }
   }

    /**
     * Permite obtener el nombre en base a un correo
     * @return Sí existe el usuario retorna su nombre, sino retorna un número de error.
     */
   @GetMapping( "/obtenerNombre" )
    public ResponseEntity <?> obtenerNombre () {
       Map<String, Object> body = new HashMap<>();

       try {
           String correo = TenantContext.getCurrentUser();
           body = emailService.obtenerDatosUsuario(correo);

           if (body.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
               return ResponseEntity.ok().body(body);
           }

           return ResponseEntity.badRequest().body(body);
       }catch (Exception e) {
           body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
           body.put(KEY_MENSAJE, e.getMessage());
           return ResponseEntity.badRequest().body(body);
       }
   }
}