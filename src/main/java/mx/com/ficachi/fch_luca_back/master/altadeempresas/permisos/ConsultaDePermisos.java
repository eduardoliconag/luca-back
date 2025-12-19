package mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos;

import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import org.springframework.stereotype.Component;
import java.util.Map;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
@Component
public class ConsultaDePermisos {

    private final UsuarioService usuarioService;

    public ConsultaDePermisos(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Permite consultar los permisos de un usuario desde redis
     * @param modulo nombre del módulo el cual se desea consultar
     * @param submodulo el nombre del submódulo el cual se desea consultar
     * @param accion es la acción de la cual es el permiso que se desea consultar
     * @return retorna true si el usuario tiene el permiso y false si no lo tiene
     */
    public boolean permisoAccesoConsulta(String modulo, String submodulo, String accion) {
        Map<String, Object> permisosUsuario = usuarioService.obtenerPermisosPorModulo(modulo, submodulo);

        boolean crear = (boolean) permisosUsuario.get("crear");
        if(submodulo.equals("bancoEmpresa")) return crear;
        boolean editar = (boolean) permisosUsuario.get("editar");
        boolean eliminar = (boolean) permisosUsuario.get("eliminar");

        switch (accion){
            case "consulta" ->{
                if(crear || editar || eliminar) return true;
            }
            case "crear" -> {
                return crear;
            }
            case "editar" -> {
                return editar;
            }
            case "eliminar" -> {
                return eliminar;
            }
            default -> {
                return false;
            }
        }
        return false;
    }


    /**
     * Permite consultar los permisos de un usuario sobre el modulo Almacen Digital
     * @param modulo nombre del módulo el cual se desea consultar
     * @param submodulo el nombre del submódulo el cual se desea consultar
     * @param accion es la acción de la cual es el permiso que se desea consultar
     * @return retorna true si el usuario tiene el permiso y false si no lo tiene
     */
    public boolean permisoAccesoConsultaAlmacenDigital(String modulo, String submodulo, String accion) {
        Map<String, Object> permisosUsuario = usuarioService.obtenerPermisosPorModulo(modulo, submodulo);

        boolean verificar = (boolean) permisosUsuario.get(CADENA_VERIFICAR);
        boolean cancelar =  (boolean) permisosUsuario.get(CADENA_CANCELAR);
        boolean descartar = (boolean) permisosUsuario.get(CADENA_DESCARTAR);
        boolean descartarYcancelar = (boolean) permisosUsuario.get(CADENA_DESCARTARYCANCELAR);
        boolean asignarCentroCosto = (boolean) permisosUsuario.get(CADENA_ASIGNARCENTRO_DE_COSTOS);
        switch (accion){
            case CADENA_VIGENTE ->{
                 return true;
            }
            case CADENA_VERIFICAR -> {
                return verificar;
            }
            case CADENA_CANCELAR -> {
                return cancelar;
            }
            case CADENA_DESCARTAR -> {
                return descartar;
            }
            case CADENA_DESCARTARYCANCELAR -> {
                return descartarYcancelar;
            }
            case  CADENA_ASIGNARCENTRO_DE_COSTOS -> {
                return asignarCentroCosto;
            }
            default -> {
                return false;
            }
        }
    }



}