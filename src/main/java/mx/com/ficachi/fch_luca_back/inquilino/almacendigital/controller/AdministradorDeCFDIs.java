package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.CFDIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping( "/fch-luca/cfdi" )
public class AdministradorDeCFDIs {

    @Autowired
    private final CFDIService cfdiServ;

    Logger logger = Logger.getLogger(AdministradorDeCFDIs.class.getName());

    public AdministradorDeCFDIs(CFDIService cfdiServ) {
        this.cfdiServ = cfdiServ;
    }

    /**
     * Permite leer los archivos y filtrarlos para solo dejar los XML de CFDIs validos.
     * @param file Archivo a subir.
     */
    @PostMapping("/subir-cfdi")
    public ResponseEntity<?> subirCFDI(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null || fileName.isBlank()){
                return ResponseEntity.badRequest().body("1");
            } else if (!fileName.endsWith(".xml")) {
                return ResponseEntity.badRequest().body("2");
            }
            return ResponseEntity.ok().body(cfdiServ.subirCFDI(file.getInputStream(), fileName).toString());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

}