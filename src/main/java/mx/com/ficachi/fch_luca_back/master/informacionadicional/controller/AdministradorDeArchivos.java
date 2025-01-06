package mx.com.ficachi.fch_luca_back.master.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.controller.DarDeAltaController;
import mx.com.ficachi.fch_luca_back.master.informacionadicional.services.ArchivoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.logging.Level;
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

    /**
     * Permite subir un archivo a la BD actual.
     * @param file Archivo a subir.
     */
    @PostMapping("/subir-archivo")
    public ResponseEntity<?> subirArchivo(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null){
                return ResponseEntity.badRequest().body("1");
            } else if (!(fileName.endsWith(".pdf") || fileName.endsWith(".xls") || fileName.endsWith(".xlsx"))) {
                return ResponseEntity.badRequest().body("2");
            }
            return ResponseEntity.ok().body(archivoServ.subirArchivo(file.getInputStream(), fileName).toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

}