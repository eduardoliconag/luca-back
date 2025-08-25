package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.ArchivoService;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/archivos" )
public class AdministradorDeArchivos {

    private final ArchivoService archivoServ;
    private final ConsultaDePermisos consultaDePermisos;

    Logger logger = Logger.getLogger(AdministradorDeArchivos.class.getName());

    public AdministradorDeArchivos(ArchivoService archivoServ, ConsultaDePermisos consultaDePermisos) {
        this.consultaDePermisos = consultaDePermisos;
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
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_ARCHIVOS_PLURAL, CADENA_CREAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null){
                return ResponseEntity.badRequest().body("1");
            } else if (!(fileName.endsWith(".pdf") || fileName.endsWith(".xls") || fileName.endsWith(EXTENSION_XLSX))) {
                return ResponseEntity.badRequest().body("2");
            }
            return ResponseEntity.ok().body(archivoServ.subirArchivo(file.getInputStream(), fileName).toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Permite extraer el archivo por medio de una ruta.
     * @param request Contiene la ruta y el nombre del archivo a extraer.
     * @return El archivo a visualizar.
     */
    @PostMapping("/visualizar-archivo")
    public ResponseEntity<?> visualizarArchivo(@RequestBody String request) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_ARCHIVOS_PLURAL, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(request);
        String nombre = json.getString("nombre");
        String ruta = json.getString("ruta");
        try {
            Path filePath = Paths.get(ruta.replace("\\", "/")).resolve(nombre).normalize();

            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                // Determine content type
                String contentType = FilesPath.determineContentType(nombre);
                if (contentType == null) {
                    contentType = "application/octet-stream"; // Default binary content
                }

                // Return the file as a streamed response
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, contentType)
                        .body(resource);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(4);
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error accediendo al archivo: " + e.getMessage());
        }
    }

    /**
     * Permite eliminar el archivo en el servidor y en la BD.
     * @param request Contiene el nombre y la ruta del archivo que será eliminado.
     */
    @DeleteMapping("/eliminar-archivo")
    public ResponseEntity<?> eliminarArchivo(@RequestBody String request) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_ARCHIVOS_PLURAL, CADENA_ELIMINAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(request);
        String nombre = json.getString("nombre");
        String ruta = json.getString("ruta");
        try {
            // Normalize the file path
            Path filePath = Paths.get(ruta.replace("\\", "/")).resolve(nombre).normalize();
            File file = filePath.toFile();

            if (file.exists() && file.isFile()) {
                boolean deleted = Files.deleteIfExists(filePath);

                if (deleted) {
                    archivoServ.eliminarArchivo(nombre);
                    return ResponseEntity.ok("0");
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("5");
                }
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("4");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error borrando el archivo: " + e.getMessage());
        }
    }

}