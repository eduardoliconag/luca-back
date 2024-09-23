package mx.com.ficachi.master.multitenant.models.entities;


import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.context.annotation.SessionScope;


public class TenantContext {

    //Almacena el identificador del tenant acutal en el contexto del hilo
    private static String tenantId;
    //Establece el tenat actual
    public static void setTenantActual(String Id){
        tenantId = Id;
    }

    //obtiene el tenant actual
    public static String getTenantActual(){
        return tenantId;
    }

    //limpia el tenant actual
    public static void clear(){
        //session.remove();
    }

}
