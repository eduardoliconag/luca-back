package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private ConsultaDePermisos consultaDePermisos;
    @Autowired
    private EmpresaService empresaService;

    @GetMapping("/lista-de-usuarios")
    public ResponseEntity<?> obtenerUsuarios(@RequestParam(value = "page", defaultValue = "0") int page,
                                             @RequestParam(required = false) String nombre,
                                             @RequestParam(required = false) String correo,
                                             @RequestParam(required = false) String tipo,
                                             @RequestParam(defaultValue = "1") int estatus) {

        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        try{
            return ResponseEntity.ok().body(usuarioService.listaGestionDeUsuarios(nombre, correo, tipo, estatus, page).getContent());
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cambiar-estatus-usuario")
    public ResponseEntity<?> cambiarEstatus(@RequestParam Long idUsuario) {
        Map<String, Object> response = new HashMap<>();
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_CONSULTA);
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

    @GetMapping("/obtener-datos-usuario")
    public ResponseEntity<?> obtenerDatosUsuario(@RequestParam Long idUsuario) {
        Map<String, Object> response = new HashMap<>();
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_CONSULTA);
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

    @PostMapping("/actualizar-usuario")
    public ResponseEntity<?> actualizarUsuario(@RequestBody String datos) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> datosMap = mapper.readValue(datos, new TypeReference<Map<String, Object>>() {});
        Map<String, Object> permisosUsuario;
        Map<String, Object> asignacionEmpresas;
        Map <String, Object> body = new HashMap<>();
        Object respuesta;

        long idCliente;
        long idUsuario;
        try {
            idUsuario = (Integer) datosMap.get("id_usuario");
            idCliente = (Integer) datosMap.get(CLIENTE_ID);

            datosMap = (Map<String, Object>) datosMap.get(CADENA_USUARIO);
            asignacionEmpresas= (Map<String, Object>) datosMap.get("empresas");
            permisosUsuario = (Map<String, Object>) datosMap.get(USUARIOGENERAL_PERMISOS);

            datosMap.put("id_cliente", idCliente);
            datosMap.put("id_usuario_general",idUsuario);
            datosMap.put("permisos", permisosUsuario);

            body = new HashMap<>();
            respuesta = usuarioService.actualizarDatosUsuario(datosMap);

            body.put(KEY_ESTATUS,respuesta);
            return (respuesta instanceof Integer && (Integer) respuesta == 0)? ResponseEntity.ok().body(body):
                    ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.badRequest().body(body);
        }
    }

    @GetMapping("/lista-de-empresas")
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
