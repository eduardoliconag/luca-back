package mx.com.ficachi.fch_luca_back.master.login.controllers;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtValidationFilter;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.login.services.SessionService.getCookieValue;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/token" )
public class ControlDeTokens {

    private final SessionService sessionServ;
    private final SimpUserRegistry registry;

    Logger logger = Logger.getLogger(ControlDeTokens.class.getName());

    public ControlDeTokens(SessionService sessionServ,
                           SimpUserRegistry registry) {
        this.sessionServ = sessionServ;
        this.registry = registry;

    }

    /**
     * Se utiliza para generar un token temporal y un token main para que el usuario no se tenga que loggear debido a
     *  una falla en su internet.
     * @param request Cadena que contiene los tokens a validar.
     */
    @PostMapping("/reconexion")
    public ResponseEntity<Map<String, Object> > aplicarReconexion(HttpServletRequest request, HttpServletResponse response) {
        try {

            String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); // Cabecera que contiene el Token Bearer.
            String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, ""); // Token recortado proveniente del Token Bearer recibido.
            int firstAt = token.indexOf("@"); // Ubicación del primer @ en el token recibido.
            int secondAt = token.indexOf("@", firstAt + 1); // Ubicación del segundo @ en el token recibido.
            String uuid = getCookieValue(request, CADENA_UUID);
            String tmp = token.substring(secondAt + 1); // Recortamos el token recibido para extraer el tTken Main usando la unicación del segundo @.
            String mn = getCookieValue(request, TOKEN_MAIN);
            String userAgent = request.getHeader("User-Agent");
            String ip = request.getHeader("X-Forwarded-For"); // Si usas proxy, nginx, etc.
            if (ip == null || ip.isBlank()) {
                ip = request.getRemoteAddr(); // IP directa si no hay proxy
            }

            String correo = TenantContext.getCurrentUser();

            Map<String, Object> body = sessionServ.comprobarFusion(correo + uuid, mn, tmp, userAgent, ip, true, response);

            if (body.containsKey(KEY_TOKENTEMPORAL) || body.containsKey(KEY_TOKENPRINCIPAL)) {
                body.remove(KEY_TOKENPRINCIPAL);
                String tokenTemp = body.get(KEY_TOKENTEMPORAL).toString();
                if(mn != null && mn.equals(tokenTemp)) {
                    body.put(KEY_TOKENPRINCIPAL, sessionServ.getTempToken(correo));
                }
                return ResponseEntity.ok(body);
            }
            return ResponseEntity.status(401).body(body);

        } catch (JSONException e) {
            logger.log(Level.SEVERE, LOGGER_ERROR_SNFORMATOJSON, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(KEY_MENSAJE, MENSAJE_ERROR_FORMATOJSON));
        } catch (Exception e) {
            logger.log(Level.SEVERE, MENSAJE_ERROR_NOCONTROLADO, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap(KEY_MENSAJE, MENSAJE_ERROR_SERVIDOR));
        }
    }

    /**
     * Endpoint para saber si la sesión se encuentra activa o no si el token main y fusion
     * se encuentra activo y coincide con el que se encuentra en Redis retorna el estado de la sesión
     * @param request son los datos de la petición de la cual se obtienen las cookies y de las mismas cookies, se obtienen los tokens
     * @return retorna un map con el estado de la sesión
     */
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


    /**
     * Metodo el cual, tras un periodo de inactividad,
     * @param request
     * @param response
     * @return
     */
    @GetMapping("/inactividad")
    public ResponseEntity<?> send(HttpServletRequest request, HttpServletResponse response) {
        try {
            Claims claims = TokenJwtConfig.parseToken(getCookieValue(request, TOKEN_MAIN));
            String correo = JwtValidationFilter.obtenerCorreoSinUUID(claims);
            String session = getCookieValue(request, CADENA_UUID);

            String mainTnk = sessionServ.getMainToken(correo + session);
            String fusionTnk = sessionServ.getFusionToken(correo + session);
            if (mainTnk == null || fusionTnk == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, MENSAJE_ERROR_USUARIO_NO_ACTIVO));
            }
            sessionServ.registerSessionMain(correo + session, mainTnk, true);
            sessionServ.registerSessionFusionActivo(correo + session, fusionTnk, response, true);
            long ttlMain = sessionServ.getSessionTTL(correo + session, true);
            return ResponseEntity.status(HttpStatus.OK).body(Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_TTLMAIN, ttlMain));
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage()));
        }
    }

    /**
     * Metodo debugger, el cual muestra la lista de los usuarios suscritos al WebSocket
     * @return retorna una lista con los datos de los usuarios conectados al WebSocket
     */
    @GetMapping("/_ws/debug/users")
    public List<Map<String, Object>> users() {
        return registry.getUsers().stream().map(u -> Map.of(
                "name", u.getName(),
                "subs", u.getSessions().stream()
                        .flatMap(s -> s.getSubscriptions().stream())
                        .map(sub -> Map.of("id", sub.getId(), "dest", sub.getDestination()))
                        .toList()
        )).toList();
    }
}