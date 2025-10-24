package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CentroDeCostoService;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/centros-de-costos" )
public class AdministradorDeCentrosDeCostos {

    private final CentroDeCostoService centroDeCostosServ;
    private final ConsultaDePermisos consultaDePermisos;

    @Autowired
    public AdministradorDeCentrosDeCostos(CentroDeCostoService centrosDeCostoServ, ConsultaDePermisos consultaDePermisos) {
        this.centroDeCostosServ = centrosDeCostoServ;
        this.consultaDePermisos = consultaDePermisos;
    }

    /**
     * Permite obtener los centros de costos que le corresponden a la BD actual.
     */
    @GetMapping("/obtener-centros-de-costos")
    public ResponseEntity<?> obtenerCentrosDeCostos() {
        return ResponseEntity.ok().body(centroDeCostosServ.obtenerCentrosDeCostos());
    }

    /**
     * Permite crear un nuevo Centro de Costo.
     * @param datos
     *          - "superior"  que indica si el nuevo centro de costo es hijo de algun otro
     *          - "nombre"  nombre del nuevo centro de costo
     * return "Estado"
     *          - 0 Centro de costo dado de alta correctamente
     */
    @PostMapping("/alta-centro-de-costo")
    public ResponseEntity<?> altaCentro(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CENTRO_DE_COSTOS, CADENA_CREAR);
        if (!permisoAcceso) {
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        JSONObject json = new JSONObject(datos);
        int superior = json.getInt("superior");
        String nombre = json.getString("nombre");
        Map<String, Object> body = centroDeCostosServ.darDeAltaCentro(superior, nombre.trim());
        if (body.get(CADENA_ESTADO).equals(0)) {
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite editar el nombre del centro dado.
     *
     * @param datos Cadena que contiene el identificador y nombre del centro a actualizar.
     */
    @PostMapping("/actualizar-centro-de-costo")
    public ResponseEntity<?> editarCentro(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CENTRO_DE_COSTOS, CADENA_EDITAR);
        if (!permisoAcceso) {
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(datos);
        int identificador = json.getInt("id");
        String nombre = json.getString("nombre");
        Map<String, Object> body = centroDeCostosServ.actualizarCentro(identificador, nombre.trim());
        if (body.get(CADENA_ESTADO).equals(0)) {
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite eliminar uno o más centros de costos dependiendo si el identificador pertenece a un centro con o sin
     * hijos.
     *
     * @param request Cadena que contiene el identificador del centro a eliminar.
     */
    @DeleteMapping("/eliminar-centro-de-costo")
    public ResponseEntity<?> eliminarArchivo(@RequestBody String request) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CENTRO_DE_COSTOS, CADENA_ELIMINAR);
        if (!permisoAcceso) {
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(request);
        int id = json.getInt("id");
        Map<String, Object> body = centroDeCostosServ.eliminarCentro(id);
        if (body.get(CADENA_ESTADO).equals(0)) {
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /***********************************PRUEBA**********************************/

    @PostMapping("/post-centro-costos")
    public ResponseEntity<?> postCentro(@RequestBody String json) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CENTRO_DE_COSTOS, CADENA_EDITAR);
        //Checa si el usuario tiene los permisos para realizar las consultas
        if (!permisoAcceso) { // Si no lo tiene:
            Map<String, Object> body = new HashMap<>();  //Se crea un mapa para detallar
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);       //El status
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);  //El detalle
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);   //Manda un 403, que indica que no esta autorizado
        }
        System.out.println("Permisos correctos, para post-centro-costos");
        JSONObject jsonObject = new JSONObject(json);
        int sup = jsonObject.getInt("superior");
        String nombre = jsonObject.getString("nombre");
        Map<String, Object> body = centroDeCostosServ.postCentro(sup, nombre);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(body);
    }


    /**
     * Obtiene los datos de la BD centros_de_costos para mostrarlos en un pageable
     * @param pageable Cadena que obtiene la cantidad de registros a leer
     * @return lista completa de los centros de costos pedidos con metadatos de la DB
     */
    @GetMapping("/pageable")
    public Page<CentroDeCosto> paginaPage(Pageable pageable) {
        return centroDeCostosServ.paginaPage(pageable);
    }


    /**
     * Obtiene los datos de la BD centros_de_costos para mostrarlos en un page
     * Jorge Mompin
     * @param pageable Cadena que obtiene la cantidad de registros a leer
     * @return lista completa de los centros de costos pedidos
     */

    @GetMapping("/page-pageable")
    public ResponseEntity<?> page(Pageable pageable) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CENTRO_DE_COSTOS, CADENA_EDITAR);
        //Checa si el usuario tiene los permisos para realizar las consultas
        if(!permisoAcceso){ // Si no lo tiene:
            Map<String, Object> body = new HashMap<>();  //Se crea un mapa para detallar
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);       //El status
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);  //El detalle
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);   //Manda un 403, que indica que no esta autorizado
        }

        Map<String, Object> body = centroDeCostosServ.page(pageable);

        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body.get("List<CentroDeCosto"));
        }
        return ResponseEntity.badRequest().body(body);
    }
}