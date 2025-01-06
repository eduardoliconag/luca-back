package mx.com.ficachi.fch_luca_back.master.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.controller.DarDeAltaController;
import mx.com.ficachi.fch_luca_back.master.informacionadicional.services.ArchivoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.logging.Logger;

@RestController
@RequestMapping( "/fch-luca/archivos" )
public class AdministradorDeArchivos {

    @Autowired
    private final ArchivoService archivoServ;

    Logger logger = Logger.getLogger(DarDeAltaController.class.getName());

    public AdministradorDeArchivos(ArchivoService archivoServ) {
        this.archivoServ = archivoServ;
    }

    /**
     * Permite obtener los archivos que le corresponden a la BD actual.
     * @param elementos Define la cantidad de elementos que contiene cada pagina.
     * @return retorna una lista de archivos.
     */
    @GetMapping("/obtener-archivos")
    public ResponseEntity<?> obtenerArchivos(@RequestParam int elementos,
                                           @RequestParam int pagina) {
        return ResponseEntity.ok().body(archivoServ.obtenerArchivosByElementos(elementos, pagina));
    }

}