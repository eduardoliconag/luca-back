package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.CFDIService;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@RestController
@RequestMapping( "/fch-luca/cfdi" )
public class AdministradorDeCFDIs {

    @Autowired
    private final CFDIService cfdiServ;

    @Autowired
    UsuarioRepository usuarioRepo;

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
            Long idUsuario = usuarioRepo.findIDPorCorreo(TenantContext.getCurrentUser());

            if (files == null || files.length == 0) {
                body.put("Estatus", 1);
                body.put("Detalle", "No se recibieron archivos.");
                return ResponseEntity.badRequest().body(body);
            }

            for (MultipartFile file : files) {
                if (validacionesDeCFDI(file, null, file.getOriginalFilename(), archInva, archVali, idUsuario)) continue;
            }

            body.put("Validos", archVali);
            body.put("Invalidos", archInva);

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Se hacen las validaciones iniciales que nos permiten asegurar que el archivo subido sea valido para luego
     *  revisarlo como un CFDI.
     * @param suelto Archivo a revisar donde se procedencia es de un MultiPartFile.
     * @param comprimido Archivo a revisar que procede de un File.
     * @param archInva Lista que almacena cadenas referentes a archivos invalidos.
     * @param archVali Lista que almacena cadenas referentes a archivos validos.
     * @param id Identificador del usuario general que subio el archivo.
     * @return <li>True - No es valido.</li> <li>False - Es valido.</li>
     */
    private boolean validacionesDeCFDI(MultipartFile suelto, File comprimido, String fileName, List<String> archInva,
                                       List<String> archVali, Long id) throws IOException {
        String resultado;
        if (fileName == null || fileName.isBlank()) {
            archInva.add("No se recibío el archivo.");
            return true;
        }
        if (!fileName.endsWith(".xml")) {
            archInva.add("El archivo " + fileName + " no es de tipo 'XML'.");
            return true;
        }

        if(suelto == null){
            resultado = cfdiServ.subirCFDI(convertirFileAInputStream(comprimido), convertirFileAInputStream(comprimido),
                    fileName, id);
        } else {
            resultado = cfdiServ.subirCFDI(suelto.getInputStream(), suelto.getInputStream(), fileName, id);
        }

        if(resultado == null){

            archVali.add("El archivo " + fileName + " se subió correctamente.");
        } else {
            archInva.add(resultado);
        }
        return false;
    }

    /**
     * Permite extraer archivos de un ZIP y filtrarlos para solo dejar los XML de CFDIs validos.
     * @param zipFile Archivo de tipo ZIP.
     */
    @PostMapping("/subir-cfdi-zip")
    public ResponseEntity<?> subirCFDIDesdeZip(@RequestParam("file") MultipartFile zipFile) {
        try {
            Map<String, Object> body = new HashMap<>();
            String name = zipFile.getOriginalFilename();

            if (zipFile.isEmpty()) {
                body.put("Estatus", 1);
                body.put("Detalle", "No se recibio el archivo.");
                return ResponseEntity.badRequest().body(body);
            }
            if (!name.endsWith(".zip")) {
                body.put("Estatus", 2);
                body.put("Detalle", "El archivo " + name + " no es de tipo 'zip'.");
                return ResponseEntity.badRequest().body(body);
            }

            List<File> extractedFiles = unzip(zipFile);
            List<String> archInva = new ArrayList<>();
            List<String> archVali = new ArrayList<>();
            Long idUsuario = usuarioRepo.findIDPorCorreo(TenantContext.getCurrentUser());

            for (File file : extractedFiles) {
                if (validacionesDeCFDI(null, file, file.getName(), archInva, archVali, idUsuario)) continue;
            }

            body.put("Validos", archVali);
            body.put("Invalidos", archInva);

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Descomprime el ZIP que recibe y lo convierte en una lista de objetos File.
     * @param zipFile Archivo a descomprimir.
     */
    private List<File> unzip(MultipartFile zipFile) throws IOException {
        List<File> extractedFiles = new ArrayList<>();
        File tempDir = Files.createTempDirectory("uploaded_cfdi").toFile();

        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File newFile = new File(tempDir, entry.getName());
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                    continue;
                }

                try (FileOutputStream fos = new FileOutputStream(newFile)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                }
                extractedFiles.add(newFile);
            }
        }
        return extractedFiles;
    }

    /**
     * Convierte un objeto de File a InputStream.
     * @param file Objeto a convertir.
     */
    public static InputStream convertirFileAInputStream(File file) throws IOException {
        return Files.newInputStream(file.toPath());
    }

}