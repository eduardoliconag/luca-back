package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.CFDIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
     * @param files Archivos a subir.
     */
    @PostMapping("/subir-cfdi")
    public ResponseEntity<?> subirCFDI(@RequestParam("files") MultipartFile[] files) {
        try {
            Map<String,Object> body = new HashMap<String,Object>();
            List<String> archInva = new ArrayList<>();
            List<String> archVali = new ArrayList<>();

            if (files == null || files.length == 0) {
                body.put("Estatus", 1);
                body.put("Detalle", "No se recibieron archivos.");
                return ResponseEntity.badRequest().body(body);
            }

            for (MultipartFile file : files) {
                if (validacionesDeCFDI(file, archInva, archVali)) continue;
            }

            body.put("Validos", archVali);
            body.put("Invalidos", archInva);

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    private boolean validacionesDeCFDI(MultipartFile file, List<String> archInva, List<String> archVali) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            archInva.add("No se recibío el archivo.");
            return true;
        }
        if (!fileName.endsWith(".xml")) {
            archInva.add("El archivo " + fileName + " no es de tipo 'XML'.");
            return true;
        }
        String resultado = cfdiServ.subirCFDI(file.getInputStream(), fileName);

        if(resultado == null){
            archVali.add("El archivo " + fileName + " se subió correctamente.");
        } else {
            archInva.add(resultado);
        }
        return false;
    }

}