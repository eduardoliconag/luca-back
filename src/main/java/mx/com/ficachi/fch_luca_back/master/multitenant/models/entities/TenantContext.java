package mx.com.ficachi.fch_luca_back.master.multitenant.models.entities;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;

import java.util.HashMap;
import java.util.Map;

public class TenantContext {
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    private static final ThreadLocal<String> currentUser = new ThreadLocal<>();
    private static Map<String, Object> listaDeConexiones = new HashMap<>();


    public static void setCurrentTenant(String tenant) {
        currentTenant.set(tenant);
        System.out.println("Usuario Context: " + getCurrentUser());
        System.out.println("Tenant Context (antes delt put): " + listaDeConexiones.get(getCurrentUser()));
        listaDeConexiones.put(getCurrentUser(), getCurrentTenant());
        System.out.println("Tenant Context: " + listaDeConexiones.get(getCurrentUser()));
    }

    public static String getCurrentTenant() {
        return currentTenant.get();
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
        if(listaDeConexiones.get(getCurrentUser()) == null){
            setCurrentTenant("fch_luca_general");
        }
    }

    public static Map<String, Object> getListaDeConexiones() {
        return listaDeConexiones;
    }
}