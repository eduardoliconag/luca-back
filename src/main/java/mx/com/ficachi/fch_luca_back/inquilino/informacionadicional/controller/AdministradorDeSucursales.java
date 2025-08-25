package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.SucursalService;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/sucursal" )
public class AdministradorDeSucursales {

    private final SucursalService sucursalServ;
    private final ConsultaDePermisos consultaDePermisos;

    Logger logger = Logger.getLogger(AdministradorDeSucursales.class.getName());

    @Autowired
    public AdministradorDeSucursales(SucursalService sucursalServ,
                                     ConsultaDePermisos consultaDePermisos) {
        this.sucursalServ = sucursalServ;
        this.consultaDePermisos = consultaDePermisos;
    }

    /**
     * Permite crear una nueva Sucursal de la empresa.
     * @param datos Cadena que contiene los datos necesarios para crear una Sucursal.
     */
    @PostMapping("/alta-sucursal")
    public ResponseEntity<?> altaSucursal(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_SUCURSALES, CADENA_CREAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        try{
            JSONObject json = new JSONObject(datos);
            String nombre = json.isNull(PLANTILLA_NOMBRECOLUMNA_NOMBRE) ? "" : json.getString(PLANTILLA_NOMBRECOLUMNA_NOMBRE);
            String codigo = json.isNull(CADENA_CODIGO) ? "" : json.getString(CADENA_CODIGO);
            Map<String, Object> body = sucursalServ.darDeAltaSucursal(nombre.trim(), codigo.trim());
            if(body.get(CADENA_ESTADO).equals(0)){
                return ResponseEntity.ok(body);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }catch (JSONException e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Extraemos todas las sucursales que coincidan con los filtros.
     * @param fNombre Cadena para filtrar por nombre.
     * @param fCodigo Cadena para filtrar por codigo postal.
     * @param elementos Número de elementos que debe haber por pagina.
     * @return Lista de Sucursales.
     */
    @GetMapping("/obtener-sucursales")
    public ResponseEntity<?> obtenerSucursales(@RequestParam String fNombre,
                                               @RequestParam String fCodigo,
                                               @RequestParam int pagina, @RequestParam int elementos) {
        return ResponseEntity.ok().body(sucursalServ.obtenerSucursales(fNombre, fCodigo, pagina, elementos));
    }

    /**
     * Retorna la información de una sucursal por medio de su identificador.
     * @param idSucursal Identificador de la sucursal a consultar.
     */
    @GetMapping ("/obtener-sucursal")
    public ResponseEntity<?> obtenerSucursal(@RequestParam Long idSucursal){
        try{
            Map<String,Object> sucursal = sucursalServ.obtenerSucursal(idSucursal);

            if(!sucursal.isEmpty()) {
                return ResponseEntity.ok().body(sucursal);
            }
            Map<String,Object> body = new HashMap<>();

            body.put(CADENA_ESTADO,4);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Permite editar una sucursal.
     * @param datos Información necesaria para hacer la actualización.
     */
    @PostMapping("/actualizar-sucursal")
    public ResponseEntity<?> editarSucursal(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_SUCURSALES, CADENA_EDITAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        try{
            JSONObject json = new JSONObject(datos);
            Long id = json.getLong("id");
            String nombre = json.isNull(PLANTILLA_NOMBRECOLUMNA_NOMBRE) ? "" : json.getString(PLANTILLA_NOMBRECOLUMNA_NOMBRE);
            String codigo = json.isNull(CADENA_CODIGO) ? "" : json.getString(CADENA_CODIGO);
            Map<String, Object> body = sucursalServ.actualizarSucursal(id, nombre.trim(), codigo.trim());
            if(body.get(CADENA_ESTADO).equals(0)){
                return ResponseEntity.ok(body);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }catch (JSONException e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Permite eliminar una sucursal.
     *  @param request Cadena que contiene el identificador de la Sucursal a eliminar.
     */
    @DeleteMapping("/eliminar-sucursal")
    public ResponseEntity<?> eliminarSucursal(@RequestBody String request) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_SUCURSALES, CADENA_ELIMINAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(request);
        Long id = json.getLong("id");
        Map<String, Object> body = sucursalServ.eliminarSucursal(id);
        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

}