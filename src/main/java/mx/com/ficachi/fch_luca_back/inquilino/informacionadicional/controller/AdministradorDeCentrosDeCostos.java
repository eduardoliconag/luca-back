package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CentroDeCostoService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping( "/fch-luca/centros-de-costos" )
public class AdministradorDeCentrosDeCostos {

    @Autowired
    private final CentroDeCostoService centroDeCostosServ;

    public AdministradorDeCentrosDeCostos(CentroDeCostoService centrosDeCostoServ) {
        this.centroDeCostosServ = centrosDeCostoServ;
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
     * @param datos Cadena que contiene los datos necesarios para crear un Centro de Costo.
     */
    @PostMapping("/alta-centro-de-costo")
    public ResponseEntity<?> altaCentro(@RequestBody String datos) {
        JSONObject json = new JSONObject(datos);
        int superior = json.getInt("superior");
        String nombre = json.getString("nombre");
        Map<String, Object> body = centroDeCostosServ.darDeAltaCentro(superior, nombre.trim());
        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite editar el nombre del centro dado.
     * @param datos Cadena que contiene el identificador y nombre del centro a actualizar.
     */
    @PostMapping("/actualizar-centro-de-costo")
    public ResponseEntity<?> editarCentro(@RequestBody String datos) {
        JSONObject json = new JSONObject(datos);
        int identificador = json.getInt("id");
        String nombre = json.getString("nombre");
        Map<String, Object> body = centroDeCostosServ.actualizarCentro(identificador, nombre.trim());
        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite eliminar uno o más centros de costos dependiendo si el identificador pertenece a un centro con o sin
     *  hijos.
     *  @param request Cadena que contiene el identificador del centro a eliminar.
     */
    @DeleteMapping("/eliminar-centro-de-costo")
    public ResponseEntity<?> eliminarArchivo(@RequestBody String request) {
        JSONObject json = new JSONObject(request);
        int id = json.getInt("id");
        Map<String, Object> body = centroDeCostosServ.eliminarCentro(id);
        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

}