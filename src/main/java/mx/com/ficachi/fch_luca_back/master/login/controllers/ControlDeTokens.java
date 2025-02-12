package mx.com.ficachi.fch_luca_back.master.login.controllers;

import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping( "/fch-luca/token" )
public class ControlDeTokens {

    @Autowired
    private final SessionService sessionServ;

    Logger logger = Logger.getLogger(ControlDeTokens.class.getName());

    public ControlDeTokens(SessionService sessionServ) {
        this.sessionServ = sessionServ;
    }

    /**
     * Se utiliza para generar un token temporal y/o main dependiendo el caso.
     * @param request Cadena que contiene los tokens a validar.
     */
    @PostMapping("/generar")
    public ResponseEntity<?> generarToken(@RequestBody String request) {
        try {

            JSONObject json = new JSONObject(request);
            String main = json.optString("mn", "");
            String temporal = json.optString("tmp", "");
            String correo = TenantContext.getCurrentUser();

            if (correo == null || correo.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Collections.singletonMap("Mensaje", "Usuario no autenticado"));
            }

            Map<String, Object> body = sessionServ.comprobarTokens(correo, main, temporal);

            if (body.containsKey("TokenTemp") || body.containsKey("TokenMain")) {
                return ResponseEntity.ok(body);
            }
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
     * Se utiliza para generar un token temporal y un token main para que el usuario no se tenga que loggear debido a
     *  una falla en su internet.
     * @param request Cadena que contiene los tokens a validar.
     */
    @PostMapping("/reconexion")
    public ResponseEntity<?> aplicarReconexion(@RequestBody String request, @RequestHeader("User-Agent") String userAgent) {
        try {

            JSONObject json = new JSONObject(request);
            String mn = json.optString("mn", "");
            String tmp = json.optString("tmp", "");
            String correo = TenantContext.getCurrentUser();

            Map<String, Object> body = sessionServ.comprobarFusion(correo, mn, tmp, userAgent);

            if (body.containsKey("TokenTemp") || body.containsKey("TokenMain")) {
                return ResponseEntity.ok(body);
            }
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

}