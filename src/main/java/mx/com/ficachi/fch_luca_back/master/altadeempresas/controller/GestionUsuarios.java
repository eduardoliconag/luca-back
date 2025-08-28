package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.KEY_MENSAJE;

@RestController
@RequestMapping("fch-luca/gestion-usuarios")
public class GestionUsuarios {
    Logger logger = Logger.getLogger(GestionUsuarios.class.getName());

    private final UsuarioService usuarioService;
    private final ConsultaDePermisos consultaDePermisos;
    private final EmpresaService empresaService;

    public GestionUsuarios(UsuarioService usuarioService, ConsultaDePermisos consultaDePermisos,
                           EmpresaService empresaService) {
        this.usuarioService = usuarioService;
        this.consultaDePermisos = consultaDePermisos;
        this.empresaService = empresaService;
    }

    /**
     * Endpoint que permite obtener la lista de usuarios.
     * @param page la página que el usuario desea consultar
     * @param nombre filtro por nombre
     * @param correo filtro por correo
     * @param tipo filtro por tipo de usuario
     * @param estatus filtro por estatus del usuario (activo o inactivo)
     * @return retorna una lista paginada de los usuarios del sistema
     */
    @GetMapping("/lista-de-usuarios")
    @Operation(
            summary = "Catalogo de usuarios",
            description = "Muestra una lista paginada de los usuarios del sistema con la posibilidad de aplicar un filtro por nombre, correo, tipo de usuario y estatus"
    )
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content = @Content(mediaType = "application/json")
    )
    public ResponseEntity<?> obtenerUsuarios(@RequestParam(value = "page", defaultValue = "0") int page,
                                             @RequestParam(required = false) String nombre,
                                             @RequestParam(required = false) String correo,
                                             @RequestParam(required = false) String tipo,
                                             @RequestParam(defaultValue = "1") int estatus) {

        boolean permisoAcceso =
                consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        try{
            return ResponseEntity.ok()
                    .body(usuarioService.listaGestionDeUsuarios(nombre, correo, tipo, estatus, page).getContent());
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Permite cambiar el estatus de un usuario de activo a inactivo y viceversa
     * @param idUsuario el ID del usuario a cambiar
     * @return retorna el estatus de la acción si es exitosa o no
     */
    @PostMapping("/cambiar-estatus-usuario")
    @Operation(
            summary = "Cambiar estatus de un usuario",
            description = "Permite cambiar el estatus de un usuario de activo a inactivo y viceversa"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "el estatus ha cambiado correctamente",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "hubo un error al cambiar el estatus del usuario",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<?> cambiarEstatus(@RequestParam Long idUsuario) {
        Map<String, Object> response = new HashMap<>();
        boolean permisoAcceso =
                consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_ELIMINAR);
        if(!permisoAcceso){
            response.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            response.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        try{
            usuarioService.cambiarEstatusUsuario(idUsuario);
            response.put(KEY_ESTATUS, CODIGO_EXITO);
            return ResponseEntity.ok().body(response);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Permite obtener los datos de un usuario
     * @param idUsuario el ID del usuario
     * @return retorna los datos del usuario
     */
    @GetMapping("/obtener-datos-usuario")
    @Operation(
            summary = "Obtener datos de un usuario",
            description = "Permite obtener los datos de un usuario"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "se obtuvieron los datos del usuario",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "hubo un error al obtener los datos del usuario",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<?> obtenerDatosUsuario(@RequestParam Long idUsuario) {
        Map<String, Object> response = new HashMap<>();
        boolean permisoAcceso =
                consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_CONSULTA);
        if(!permisoAcceso){
            response.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            response.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        try{
            response = usuarioService.consultarDatosUsuario(idUsuario);
            return ResponseEntity.ok().body(response);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Muestra una lista paginada de las empresas a las que el usuario puede ser asignado
     * @param page la pagina a consultar
     * @param nombreRazon filtra las empresas por el nombre o la razón social
     * @return retorna la lista paginada de empresas junto con sus metadatos
     */
    @GetMapping("/lista-de-empresas")
    @Operation(
            summary = "Obtener empresas",
            description = "Muestra una lista paginada de empresas a las que el usuario puede ser asignado"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "se obtuvieron las empresas",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "hubo un error al obtener las empresas",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<?> obtenerEmpresas(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(required = false) String nombreRazon){
        try{
            return ResponseEntity.ok().body(empresaService.listaEmpresasGestionUsuario(nombreRazon, page));
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


}
