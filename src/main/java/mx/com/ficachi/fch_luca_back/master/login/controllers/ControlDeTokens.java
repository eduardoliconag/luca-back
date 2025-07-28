package mx.com.ficachi.fch_luca_back.master.login.controllers;

import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping( "/fch-luca/token" )
public class ControlDeTokens {

    private final SessionService sessionServ;

    Logger logger = Logger.getLogger(ControlDeTokens.class.getName());

    public ControlDeTokens(SessionService sessionServ) {
        this.sessionServ = sessionServ;
    }


    /**
     * Se utiliza para generar un token temporal y/o main dependiendo el caso.
     * @param request Cadena que contiene los tokens a validar.
     */
    /*@PostMapping("/generar")
    public ResponseEntity<Map<String, Object> > generarToken(@RequestBody String request) {
        try {

            JSONObject json = new JSONObject(request);
            String main = json.optString(KEY_TOKENPRINCIPAL, CARACTER_VACIO);
            String temporal = json.optString(KEY_TOKENTEMPORAL, CARACTER_VACIO);
            String correo = TenantContext.getCurrentUser();

            if (correo == null || correo.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Collections.singletonMap(KEY_MENSAJE, MENSAJE_ERROR_AUTENTICACION));
            }

            Map<String, Object> body = sessionServ.comprobarTokens(correo, main, temporal);

            if (body.containsKey(KEY_TOKENTEMPORAL) || body.containsKey(KEY_TOKENPRINCIPAL)) {
                return ResponseEntity.ok(body);
            }
            return ResponseEntity.status(401).body(body);

        } catch (JSONException e) {
            logger.log(Level.SEVERE,LOGGER_ERROR_SNFORMATOJSON + e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(KEY_MENSAJE, MENSAJE_ERROR_FORMATOJSON));
        } catch (Exception e) {
            logger.log(Level.SEVERE, MENSAJE_ERROR_NOCONTROLADO + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap(KEY_MENSAJE, MENSAJE_ERROR_SERVIDOR));
        }
    }

    /**
     * Se utiliza para generar un token temporal y un token main para que el usuario no se tenga que loggear debido a
     *  una falla en su internet.
     * @param request Cadena que contiene los tokens a validar.
     */
    /*@PostMapping("/reconexion")
    public ResponseEntity<Map<String, Object> > aplicarReconexion(@RequestBody String request, @RequestHeader(CADENA_USERAGENT) String userAgent) {
        try {

            JSONObject json = new JSONObject(request);
            String mn = json.optString(KEY_TOKENPRINCIPAL, CARACTER_VACIO);
            String tmp = json.optString(KEY_TOKENTEMPORAL, CARACTER_VACIO);
            String correo = TenantContext.getCurrentUser();

            Map<String, Object> body = sessionServ.comprobarFusion(correo, mn, tmp, userAgent);

            if (body.containsKey(KEY_TOKENTEMPORAL) || body.containsKey(KEY_TOKENPRINCIPAL)) {
                return ResponseEntity.ok(body);
            }
            return ResponseEntity.status(401).body(body);

        } catch (JSONException e) {
            logger.log(Level.SEVERE, LOGGER_ERROR_SNFORMATOJSON + e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(KEY_MENSAJE, MENSAJE_ERROR_FORMATOJSON));
        } catch (Exception e) {
            logger.log(Level.SEVERE, MENSAJE_ERROR_NOCONTROLADO + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap(KEY_MENSAJE, MENSAJE_ERROR_SERVIDOR));
        }
    }*/

    @GetMapping("/sesion-activa")
    public ResponseEntity<Map<String, Object> > sesionActiva(HttpServletRequest request) {
        Map<String, Object> body;

        body = sessionServ.sesionActiva(request);
        if(body.get(CADENA_SESION_ACTIVA).equals(true)) {
            return ResponseEntity.ok(body);
        }else{
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }
    }

}