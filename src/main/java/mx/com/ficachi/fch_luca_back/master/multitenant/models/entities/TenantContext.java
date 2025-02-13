package mx.com.ficachi.fch_luca_back.master.multitenant.models.entities;


import io.jsonwebtoken.Claims;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;

import java.util.HashMap;
import java.util.Map;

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
    private static final Map<String, Object> lastCurrentTenantList = new HashMap<>();
    /**
     * Almacena una lista donde se relaciona por correo la BD actual donde esta cada usuario.
     */
    private static Map<String, Object> listaDeConexiones = new HashMap<>();


    public static final String GENERALDB = "fch_luca_general";


    /**
     * Se encarga de actualizar todos los datos cuando hay un cambio de BD.
     * @param tenant Nombre de la bd a la cual se va a cambiar.
     */
    public static void setCurrentTenant(String tenant) {
        StringBuilder seguimiento = new StringBuilder();

        currentTenant.set(tenant);
        seguimiento.append("Usuario: " + getCurrentUser() + " / ");
        seguimiento.append("Tenant anterior: " + listaDeConexiones.get(getCurrentUser()) + " / ");
        listaDeConexiones.put(getCurrentUser(), getCurrentTenant());
        seguimiento.append("Tenant actual: " + listaDeConexiones.get(getCurrentUser()));
        System.out.println(seguimiento.toString()+"\n");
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
        currentUser.set(claims.getSubject());
    }

    /**
     * Asigna el correo del usuario actual por medio de su correo.
     */
    public static void setCurrentUserByCorreo(String correo) {
        currentUser.set(correo);
    }

    public static Map<String, Object> getListaDeConexiones() {
        return listaDeConexiones;
    }

    private static void setLastCurrentTenant() {
        lastCurrentTenantList.put(getCurrentUser(), getCurrentTenant());
    }

    private static Map<String, Object> getLastCurrentTenantList() {
        return lastCurrentTenantList;
    }

    /**
     * Hace el proceso de cambio de la BD de la emrpesa actual a la BD General.
     */
    public static void regresarAGeneral(){
        setLastCurrentTenant();
        System.out.print(" INTERACCIÓN AUTOMATICA 'Regresar a General' ");
        setCurrentTenant(TenantContext.GENERALDB);
    }

    /**
     * Se usa para cuando estamos en la BD General nos retorne a la BD de la empresa.
     */
    public static void regresarALastTenant(){
        System.out.print(" INTERACCIÓN AUTOMATICA 'Regresar al Tenant anterior' ");
        setCurrentTenant(getLastCurrentTenantList().get(getCurrentUser()).toString());
        getLastCurrentTenantList().remove(getCurrentUser());
    }

    /**
     * Obtiene la validación de la ultima interacción.
     * <li>TRUE - La ultimá interacción fue por el usuario.</li>
     * <li>FALSE - La ultimá interacción fue por actualización de token temporal.</li>
     */
    public static Boolean getCurrentInteraction() {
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

}