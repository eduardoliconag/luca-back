package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CentroDeCostoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}