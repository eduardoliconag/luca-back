package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.PeticionHTTP;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CentroDeCostoService;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/centros-de-costos" )
public class AdministradorDeCentrosDeCostos {

    private final CentroDeCostoService centroDeCostosServ;
    private final ConsultaDePermisos consultaDePermisos;
    private final PeticionHTTP peticionHTTP;

    @Autowired
    public AdministradorDeCentrosDeCostos(CentroDeCostoService centrosDeCostoServ, ConsultaDePermisos consultaDePermisos,
                                            PeticionHTTP peticionHTTP) {
        this.centroDeCostosServ = centrosDeCostoServ;
        this.consultaDePermisos = consultaDePermisos;
        this.peticionHTTP = peticionHTTP;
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

    /**
     * Obtiene los datos de la BD centros_de_costos para mostrarlos en un page
     * @param pageable Cadena que obtiene la cantidad de registros a leer
     * @return lista completa de los centros de costos pedidos
     */
    @GetMapping("/extraer-page-centro-costos")
    public ResponseEntity<?> page(Pageable pageable, String nombre) {
        ResponseEntity<Map<String, Object>> respuestaDelHelper = peticionHTTP.ejecutarPeticionHttp(() ->
                centroDeCostosServ.page(pageable, nombre)
        );
        if (respuestaDelHelper.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> body = respuestaDelHelper.getBody();
            if (body != null && body.containsKey(KEY_RESULTADO)) {
                return ResponseEntity.ok(body.get(KEY_RESULTADO));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Respuesta de servicio exitosa pero malformada.");
            }
        } else {
            return respuestaDelHelper;
        }
    }
}