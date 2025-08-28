package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.UsuarioEmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping ("/fch-luca/baja-empresas")
public class DarDeBajaController {

    private final UsuarioEmpresaService usuarioEmpresaService;

    public DarDeBajaController(UsuarioEmpresaService usuarioEmpresaService) {
        this.usuarioEmpresaService = usuarioEmpresaService;
    }

    /**
     * Metodo para eliminar o desactivar un usuario
     * @param correo el correo del usuario que se desea eliminar
     * @return retorna un mensaje de exito o error en caso de que algo salga mal
     */
    @GetMapping ("/eliminar-usuario")
    public ResponseEntity<?> eliminarUsuario (String correo){
        try {
            if (correo != null) {
                usuarioEmpresaService.borrarEmpresaUsuario(correo);
                return ResponseEntity.ok("Se ha eliminado el usuario correctamente");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El correo es nulo");
        }catch (Exception e){
            return ResponseEntity.badRequest().body("No se ha podido eliminar el usuario");
        }
    }
}
