package mx.com.ficachi.fch_luca_back.master.multitenant.models.entities;


public class TenantContext {

    //Almacena el identificador del tenant actual en el contexto del hilo
    private static String tenantId;
    private static String lastTenantId;

    public static final String BDGENERAL = "fch_luca_general";
    public static final String BDRECURSOS = "fch_recursos";

    //Establece el tenat actual
    public static void setTenantActual(String Id){
        if(tenantId == null){
            lastTenantId = BDGENERAL;
        } else {
            lastTenantId = tenantId;
        }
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

    public static String getLastTenantId() {
        return lastTenantId;
    }
}