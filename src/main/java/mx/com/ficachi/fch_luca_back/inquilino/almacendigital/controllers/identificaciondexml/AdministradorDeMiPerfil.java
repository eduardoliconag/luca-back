package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers.identificaciondexml;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.configuration.SessionNotifier;
import mx.com.ficachi.fch_luca_back.master.login.services.EmailService;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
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
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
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
            if(!sessionServ.isFusionLoggedIn(correo + session)){
                body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                body.put(KEY_MENSAJE, MENSAJE_ERROR_USUARIO_NO_ACTIVO);
                return ResponseEntity.badRequest().body(body);
            }
            sessionServ.logoutPorSesion(correo, session, true);
            TenantContext.limpiarListasPorLogOut();
            SessionService.eliminarCookies(response);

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


    /**
     * Permite cerrar la sesión del usuario que mando la solicitud o notificar a la otra sesión que debe cerrarse.
     *
     * @param response se solicita para poder eliminar las cookies del usuario principal dentro del sistema
     * @param request se solicita para poder obtener el valor de las cookies del usuario principal
     * @param cerrarActual es un booleano que permite indicar si se debe cerrar la sesión actual o si se debe notificar el cierre de la otra
     * @return retorna un json con el estatus y el mensaje dependiendo del caso
     */
    @PostMapping("/cerrar-sesion-duplicada")
    public ResponseEntity<?> seleccionCerrarSesion(HttpServletResponse response,
                                                   HttpServletRequest request,
                                                   @RequestParam boolean cerrarActual) {
        Map<String, Object> body = new HashMap<>();
        try {
            String correo = TenantContext.getCurrentUser();

            if (!sessionServ.isSessionLoggedIn(correo)) {
                body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                body.put(KEY_MENSAJE, MENSAJE_ERROR_USUARIO_NO_ACTIVO);
                return ResponseEntity.badRequest().body(body);
            }

            String sessionA = SessionService.getCookieValue(request, CADENA_UUID);
            List<Object> sesiones = sessionServ.getSessions(correo); // LRANGE
            if (sesiones == null || sesiones.isEmpty()) {
                body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                body.put(KEY_MENSAJE, "No hay sesiones activas para el usuario.");
                return ResponseEntity.badRequest().body(body);
            }

            // Encuentra la "otra" sesión (B) si existe
            String sessionB = String.valueOf(sesiones.stream()
                    .filter(u -> !Objects.equals(u, sessionA))
                    .findFirst()
                    .orElse(null));

            if (cerrarActual) {
                // Cerrar ESTA sesión (A)
                sessionServ.logoutPorSesion(correo, sessionA, false); // invalida tokens A
                sessionServ.removeSession(correo, sessionA);          // LREM A
                if (sessionB != null) {
                    sessionServ.promoteAsPrimary(correo, sessionB);
                }
                SessionService.eliminarCookies(response);

            } else {
                // Cerrar la OTRA sesión (B)
                if (sessionB == null) {
                    body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                    body.put(KEY_MENSAJE, "No existe sesión duplicada que cerrar.");
                    return ResponseEntity.badRequest().body(body);
                }
                sessionServ.removeSession(correo, sessionB);

                // Aviso WS SOLO a B
                sessionNotifier.notificarCierreSesionEspecifica(correo, sessionB);
            }

            // Si ya no hay sesiones, borra la lista
            List<Object> restantes = sessionServ.getSessions(correo);
            if (restantes == null || restantes.isEmpty()) {
                sessionServ.deleteSessionSet(correo);
            }

            body.put(KEY_ESTATUS, CODIGO_EXITO);
            body.put(KEY_MENSAJE, "Sesión cerrada correctamente.");
            return ResponseEntity.ok(body);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.badRequest().body(body);
        }
    }


}