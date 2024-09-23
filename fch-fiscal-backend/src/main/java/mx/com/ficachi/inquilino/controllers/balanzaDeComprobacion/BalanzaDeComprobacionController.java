package mx.com.ficachi.inquilino.controllers.balanzaDeComprobacion;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.BalanzaDeComprobacion;
import mx.com.ficachi.inquilino.models.catalogoDeCuentas.CatalogoDeCuentas;
import mx.com.ficachi.inquilino.services.balanzaDeComprobacion.BalanzaDeComprobacionService;
import mx.com.ficachi.inquilino.services.balanzaDeComprobacion.BalanzaService;
import mx.com.ficachi.inquilino.services.balanzaDeComprobacion.DetallesBalanzaService;
import mx.com.ficachi.inquilino.services.catalogoDeCuentas.CatalogoDeCuentasService;
import mx.com.ficachi.inquilino.services.catalogoDeCuentas.ClasificacionCuentaService;
import mx.com.ficachi.inquilino.services.procesamientoDeArchivos.ArchivoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/fch-fiscal")
public class BalanzaDeComprobacionController {

    @Autowired
    private ArchivoService archivoService;
    @Autowired
    private DetallesBalanzaService detalleService;
    @Autowired
    private BalanzaService balanzaService;
    @Autowired
    private BalanzaDeComprobacionService balanzaDeComprobacionService;
    @Autowired
    private CatalogoDeCuentasService catalogoDeCuentasService;
    @Autowired
    private ClasificacionCuentaService cuentaService;

    @PostMapping("/subida")
    public ResponseEntity<?> subidaArchivos(@RequestParam(value = "archivo", required = false) MultipartFile archivo,
                                            @RequestParam(value = "indiceHoja", required = false, defaultValue = "all") String indiceHoja,
                                            @RequestParam(value = "mes", required = false) Integer mes
    ) throws IOException {
        Map<String, Object> response = new HashMap<>();
        try {
            archivoService.procesarArchivo(archivo, indiceHoja, mes);
            Page<BalanzaDeComprobacion> obtenerBalanza = balanzaDeComprobacionService.obtenerBalanzaPaginada("", "", 0, 60);

            // Construir la respuesta
            response.put("BalanzadeComprobacion", obtenerBalanza);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("error", "Error al procesar el archivo: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (RuntimeException e) {
            response.put("error", "Ha habido un error en el proceso: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/balanza_de_comprobacion")
    public Page<BalanzaDeComprobacion> obtenerBalanza(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "cuenta", required = false, defaultValue = "") String noCuenta,
            @RequestParam(value = "descripcion", required = false, defaultValue = "") String descripcion) {

        if ("null".equals(noCuenta)) {
            noCuenta = "";
        }
        if ("null".equals(descripcion)) {
            descripcion = "";
        }

        int size = 50;
        int pageSize = size * (page + 1);
        Pageable pageable = PageRequest.of(page, pageSize);

        return balanzaDeComprobacionService.obtenerBalanzaPaginada(noCuenta, descripcion, page, size);
    }

    @DeleteMapping("/eliminar_detalles_balanza")
    public ResponseEntity<?> eliminarDetallesBalanza(
            @RequestParam(value = "periodo_ejercicio", required = false) Integer periodoEjercicio,
            @RequestParam(value = "periodo_mes", required = false) Integer periodoMes) {
        try {
            detalleService.eliminarPorPeriodo(periodoEjercicio, periodoMes);
            return ResponseEntity.ok("Detalles de Balanza eliminados con éxito");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Ha ocurrido un error eliminando los elementos: " + e.getMessage());
        }
    }

    @GetMapping("/catalogo_de_cuentas")
    public Page<CatalogoDeCuentas> obtenerCatalogoDeCuentas(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "cuenta", required = false, defaultValue = "") String cuenta,
            @RequestParam(value = "descripcion", required = false, defaultValue = "") String descripcion) {

        if ("null".equals(cuenta)) {
            cuenta = "";
        }
        if ("null".equals(descripcion)) {
            descripcion = "";
        }
        int size = 50;
        int pageSize = size * (page + 1);
        Pageable pageable = PageRequest.of(page, pageSize);

        return catalogoDeCuentasService.obtenerCatalogoDeCuentasPaginado(cuenta, descripcion, page, size);
    }

    @PutMapping("/naturaleza")
    public ResponseEntity<?> actualizarNaturaleza(@RequestParam(value = "id", required = true) Integer idCuenta,
                                                  @RequestParam(value = "naturaleza", required = true) String naturaleza,
                                                  @RequestParam(value = "heredar", defaultValue = "false")boolean heredar) {
        if(naturaleza == null || naturaleza.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Campo requerido no capturado");
        }
        cuentaService.actualizarNaturaleza(idCuenta, naturaleza, heredar);
        return ResponseEntity.ok("Naturaleza establecida correctamente");
    }
}