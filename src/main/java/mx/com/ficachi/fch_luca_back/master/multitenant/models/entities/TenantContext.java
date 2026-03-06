package mx.com.ficachi.fch_luca_back.master.multitenant.models.entities;


import io.jsonwebtoken.Claims;
import lombok.Getter;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

/**
 * Clase que contiene información del usuario actual.
 */
public class TenantContext {
    /**
     * Almacena en un hilo independiente el nombre de la BD que se esta usando actualmente.
     */
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    /**
     * Almacena en un hilo independiente el correo del usuario que esta loggeado actualmente.
     */
    private static final ThreadLocal<String> currentUser = new ThreadLocal<>();
    /**
     * Almacena en un hilo independiente TRUE si la ultima interacción fue por parte del usuario y FALSE
     *  si la ultima interacción fue generada por la autenticación del token temporal para el usuario que esta loggeado
     *  actualmente.
     */
    private static final Map<String, Boolean> currentInteractionList = new HashMap<>();
    /**
     * Almacena una lista donde se relaciona por correo a la ulitma BD donde estubo loggeado el usuario antes de la
     *  actual.
     */
    private static final Map<String, String> lastCurrentTenantList = new HashMap<>();
    /**
     * Almacena una lista donde se relaciona por correo la BD actual donde esta cada usuario.
     */
    @Getter
    private static final Map<String, String> listaDeConexiones = new HashMap<>();

    static Logger logger = Logger.getLogger(TenantContext.class.getName());


    private TenantContext() {
        throw new IllegalStateException(CADENA_CLASEDEUTILERIA);
    }

    /**
     * Se encarga de actualizar todos los datos cuando hay un cambio de BD.
     * @param tenant Nombre de la bd a la cual se va a cambiar.
     */
    public static void setCurrentTenant(String tenant) {
        currentTenant.set(tenant.toLowerCase());

        String usuario = getCurrentUser();
        String tenantAnterior = listaDeConexiones.get(usuario);
        listaDeConexiones.put(usuario, getCurrentTenant().toLowerCase());
        String tenantActual = listaDeConexiones.get(usuario);

        String mensaje = String.format(
                "Usuario: %s / Tenant anterior: %s / Tenant actual: %s",
                usuario, tenantAnterior, tenantActual
        );

        logger.log(Level.INFO, mensaje);
    }

    /**
     * Devuelve el nombre de la BD actual.
     */
    public static String getCurrentTenant() {
        return currentTenant.get();
    }

    /**
     * Devuelve el RFC de la empresa actual.
     */
    public static String getCurrentRfc(){
        return currentTenant.get().substring(9).toUpperCase();
    }

    public static void clear() {
        currentTenant.remove();
        currentUser.remove();
    }

    /**
     * Devuelve el correo del usuario actual.
     */
    public static String getCurrentUser() {
        return currentUser.get();
    }

    /**
     * Asigna el correo del usuario actual.
     */
    public static void setCurrentUser(String token) {
        Claims claims = TokenJwtConfig.parseToken(token);
        String correo = claims.getSubject();
        if(correo.contains(":") && correo.split(":").length >= 2){
            correo = correo.split(":")[0];
        }
        currentUser.set(correo);
    }

    /**
     * Asigna el correo del usuario actual por medio de su correo.
     */
    public static void setCurrentUserByCorreo(String correo) {
        currentUser.set(correo);
    }

    private static void setLastCurrentTenant() {
        lastCurrentTenantList.put(getCurrentUser(), getCurrentTenant().toLowerCase());
    }

    private static Map<String, String> getLastCurrentTenantList() {
        return lastCurrentTenantList;
    }

    /**
     * Hace el proceso de cambio de la BD de la emrpesa actual a la BD General.
     */
    public static void regresarAGeneral(){
        setLastCurrentTenant();
        logger.log(Level.INFO, TENANTCONTEXT_AUTOMATICA + TENANTCONTEXT_REGRESARGENERAL);
        setCurrentTenant(TENANTCONTEXT_GENERALDB);
    }

    /**
     * Se usa para cuando estamos en la BD General nos retorne a la BD de la empresa.
     */
    public static void regresarALastTenant(){
        logger.log(Level.INFO, TENANTCONTEXT_AUTOMATICA + TENANTCONTEXT_REGRESARANTERIOR);
        setCurrentTenant(getLastCurrentTenantList().get(getCurrentUser()));
        getLastCurrentTenantList().remove(getCurrentUser());
    }

    /**
     * Obtiene la validación de la ultima interacción.
     * <li>TRUE - La ultimá interacción fue por el usuario.</li>
     * <li>FALSE - La ultimá interacción fue por actualización de token temporal.</li>
     */
    public static boolean getCurrentInteraction() {
        return currentInteractionList.get(currentUser.get());
    }

    /**
     * Asigna quien fue el que ocasiono la ultima interacción del usuario actual.
     * <li>TRUE - La ultimá interacción fue por el usuario.</li>
     * <li>FALSE - La ultimá interacción fue por actualización de token temporal.</li>
     */
    public static void setCurrentInteraction(Boolean interaction) {
        currentInteractionList.put(currentUser.get(), interaction);
    }

    public static void limpiarListasPorLogOut(){
        listaDeConexiones.remove(currentUser.get());
        lastCurrentTenantList.remove(currentUser.get());
        currentInteractionList.remove(currentUser.get());
    }

    public static void setTenantContext(String correo, String rfc) {
        TenantContext.setCurrentUserByCorreo(correo);
        TenantContext.setCurrentTenant(CADENA_PRETENANT + rfc.toLowerCase());
    }

}