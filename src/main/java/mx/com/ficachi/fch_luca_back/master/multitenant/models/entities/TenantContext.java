package mx.com.ficachi.fch_luca_back.master.multitenant.models.entities;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;

import java.util.HashMap;
import java.util.Map;

public class TenantContext {
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    private static final ThreadLocal<String> currentUser = new ThreadLocal<>();
    private static final Map<String, Object> lastCurrentTenantList = new HashMap<>();
    private static Map<String, Object> listaDeConexiones = new HashMap<>();
    public static final String GENERALDB = "fch_luca_general";


    public static void setCurrentTenant(String tenant) {
        currentTenant.set(tenant);
        System.out.println("Usuario: " + getCurrentUser());
        System.out.println("Tenant anterior: " + listaDeConexiones.get(getCurrentUser()));
        listaDeConexiones.put(getCurrentUser(), getCurrentTenant());
        System.out.println("Tenant actual: " + listaDeConexiones.get(getCurrentUser()));
    }

    public static String getCurrentTenant() {
        return currentTenant.get();
    }

    public static String getCurrentRfc(){
        return currentTenant.get().substring(9).toUpperCase();
    }

    public static void clear() {
        currentTenant.remove();
    }

    public static String getCurrentUser() {
        return currentUser.get();
    }

    public static void setCurrentUser(String user) {
        Claims claims = Jwts.parser()
                .verifyWith(TokenJwtConfig.SECRET_KEY)
                .build()
                .parseSignedClaims(user)
                .getPayload();
        currentUser.set(claims.getSubject());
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

    public static void regresarAGeneral(){
        setLastCurrentTenant();
        System.out.println("            Regresar a General            ");
        setCurrentTenant(TenantContext.GENERALDB);
    }

    public static void regresarALastTenant(){
        System.out.println("            Regresar al Tenant anterior            ");
        setCurrentTenant(getLastCurrentTenantList().get(getCurrentUser()).toString());
        getLastCurrentTenantList().remove(getCurrentUser());
    }
}