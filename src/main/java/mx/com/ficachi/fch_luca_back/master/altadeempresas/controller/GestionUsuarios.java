package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.KEY_MENSAJE;

@RestController
@RequestMapping("/gestion-usuarios")
public class GestionUsuarios {
    Logger logger = Logger.getLogger(GestionUsuarios.class.getName());

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/actualizar-usuario")
    public ResponseEntity<?> actualizarUsuario(@RequestBody String datos) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> datosMap = mapper.readValue(datos, new TypeReference<Map<String, Object>>() {});
        Map<String, Object> permisosUsuario;
        Map <String, Object> body = new HashMap<>();
        Object respuesta;

        long idCliente;
        long idUsuario;
        try {
            idUsuario = (Integer) datosMap.get("id_usuario");
            idCliente = (Integer) datosMap.get(CLIENTE_ID);

            datosMap = (Map<String, Object>) datosMap.get(CADENA_USUARIO);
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
}
