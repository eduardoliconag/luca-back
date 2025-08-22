package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.configuration.SessionNotifier;
import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtAuthenticationFilter;
import mx.com.ficachi.fch_luca_back.master.login.services.EmailService;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/mi-perfil" )
public class AdministradorDeMiPerfil {

    private final EmailService emailServ;
    private final SessionService sessionServ;
    private SessionNotifier sessionNotifier;


    Logger logger = Logger.getLogger(AdministradorDeMiPerfil.class.getName());

    public AdministradorDeMiPerfil(EmailService emailServ, SessionService sessionServ, SessionNotifier sessionNotifier) {
        this.emailServ = emailServ;
        this.sessionServ = sessionServ;
        this.sessionNotifier = sessionNotifier;
    }

    /**
     * Se encarga de modificar la contraseña que esta almacenada en la BD siempre y cuando los valores dados sean validos.
     * @param datos Contiene cadenas que funjen como la contraseña actual, la nueva y la confirmación de la nueva.
     * @return <li>Estado - 0 Se realizo el cambio correctamente</li>
     * <li>Estado - 5 Hubo un problema con los valores ingresados.</li>
     * <li>Mensaje - Define el error que ocurrio durante el proceso.</li>
     */
    @PostMapping("/cambiar-contrasena")
    public ResponseEntity<?> cambiarContrasena(@RequestBody String datos){
        try{
            JSONObject json = new JSONObject(datos);

            String actual = json.getString(CADENA_ACTUAL);
            String nueva = json.getString(CADENA_NUEVA);
            String confirmacion = json.getString(CADENA_CONFIRMACION);
            Map<String,Object> body = emailServ.cambiarContrasena(actual, nueva, confirmacion);

            if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
                return ResponseEntity.ok().body(body);
            }
            return ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO,
                    KEY_MENSAJE, e.getMessage()));
        }

    }

    /**
     * Permite cerrar la sesión del usuario que mando la solicitud.
     */
    @GetMapping("/cerrarSesion")
    public ResponseEntity<?> cerrarSesionDelUsuario(HttpServletResponse response, HttpServletRequest request){
        Map<String, Object> body = new HashMap<>();
        try {
            String correo = TenantContext.getCurrentUser();
            String session = SessionService.getCookieValue(request, CADENA_UUID);
            if(!sessionServ.isFusionLoggedIn(correo)){
                body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                body.put(KEY_MENSAJE, "El usuario no se encuentra loggeado.");
                return ResponseEntity.badRequest().body(body);
            }
            sessionServ.logoutUser(correo + session);
            TenantContext.limpiarListasPorLogOut();
            SessionService.eliminarCookies(response);

            sessionServ.deleteSessionSet(correo);
            body.put(KEY_ESTATUS, CODIGO_EXITO);
            body.put(KEY_MENSAJE, "Sesión cerrada correctamente.");
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.badRequest().body(body);
        }
    }


    //La sesion 0 es la principal la 1 es la nueva
    @PostMapping("/cerrar-sesion-duplicada")
    public ResponseEntity<?> seleccionCerrarSesion(HttpServletResponse response, HttpServletRequest request, @RequestParam boolean cerrarActual){
        Map<String, Object> body = new HashMap<>();
        try {
            String correo = TenantContext.getCurrentUser();

        if (!sessionServ.isSessionLoggedIn(correo)) {
                body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                body.put(KEY_MENSAJE, "El usuario no se encuentra loggeado.");
                return ResponseEntity.badRequest().body(body);
            }

            String sessionA = SessionService.getCookieValue(request, CADENA_UUID);
            List<String> sesiones = sessionServ.getSessionsSet(correo);
            String sessionB = sesiones.stream()
                    .filter(u -> !Objects.equals(u, sessionA))
                    .findFirst()
                    .orElse(null);
            if (cerrarActual){
                sessionServ.logoutPorSesion(correo, sessionA);
                sesiones.removeIf(u -> Objects.equals(u, sessionA));
                sessionServ.registerPrimarySession(correo, sessionB);
                sessionServ.registerSessionsSet(correo, sesiones);
                SessionService.eliminarCookies(response);
            }else{
                sessionNotifier.notificarCierreSesionEspecifica(correo, sessionB);
            }

            if(!sesiones.isEmpty()) {
                sessionServ.registerSessionsSet(correo, sesiones);
            }else{
                sessionServ.deleteSessionSet(correo);
                sessionServ.deletePrimarySession(correo);

            }
            body.put(KEY_ESTATUS, CODIGO_EXITO);
            body.put(KEY_MENSAJE, "Sesión cerrada correctamente.");
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.badRequest().body(body);
        }
    }

}