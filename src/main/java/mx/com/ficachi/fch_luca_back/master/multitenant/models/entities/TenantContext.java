package mx.com.ficachi.fch_luca_back.master.multitenant.models.entities;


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


