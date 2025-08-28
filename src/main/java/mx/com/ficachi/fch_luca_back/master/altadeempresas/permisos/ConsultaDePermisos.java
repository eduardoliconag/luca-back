package mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos;

import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import org.springframework.stereotype.Component;

import java.util.Map;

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
}