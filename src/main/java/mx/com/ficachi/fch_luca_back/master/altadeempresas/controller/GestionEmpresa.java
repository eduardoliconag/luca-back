package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import jakarta.annotation.Resource;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Controller
@RequestMapping ("/fch-luca/gestion-empresas")
public class GestionEmpresa {
    @Autowired
    EmpresaService empresaService;

    Logger logger = Logger.getLogger(GestionEmpresa.class.getName());

    /**
     * Recibe las empresas registradas en la base de datos
     * @param nombre corresponde al nombre completo o la razon social dependiendo del tipo de persona
     * @param nombreComercial filtro capturable
     * @param rfc el rfc a hacer match
     * @param nombreGrupo filtro captuable, que es opcional en la base de datos
     * @param numeroPagina el valor que por defecto es 0
     * @return retorna una lista de usuarios con la cual haya hecho match con: nombre, nombreComercial, rfc,
     * nombreGrupo, numeroPagina
     */
    @GetMapping ("/obtener-empresas")
    public ResponseEntity<?> obtenerEmpresasRegistradas(
            @RequestParam String nombre, @RequestParam String nombreComercial, @RequestParam String rfc,
            @RequestParam String nombreGrupo,@RequestParam Long idCliente,
            @RequestParam int estatus, @RequestParam int numeroPagina){
        try {
            return ResponseEntity.ok().body(
                    empresaService.obtenerEmpresasRegistradas(
                            nombre, nombreComercial, rfc, nombreGrupo,idCliente,estatus, numeroPagina).getContent());
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Descarga el archivo excel de la plantilla
     * @return descarga la plantilla para cargar empresas vacia
     */
    @GetMapping("/descargar-plantilla")
    public ResponseEntity<?> descargarPlantilla() {
        String rute = FilesPath.ABSOLUTE_PATH + "IMP_Plantilla\\Formato_importar_Empresas(plantilla).xlsx";
        File plantilla = new File(rute);

        // Depuración: Verificar la ruta del archivo
        System.out.println("Ruta del archivo: " + rute);

        if (!plantilla.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("4"+ plantilla);
        }

        try {
            Path path = plantilla.toPath();
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + plantilla.getName())
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(plantilla.length())
                    .body(resource);
        } catch (IOException e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            e.printStackTrace(); // Depuración de la excepción
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * exporta todas las empresas del cliente en un documento excel
     * @return descarga un archivo excel con las empresas cargadas en el
     */
    @GetMapping ("/exportar-empresas")
    public ResponseEntity<?> exportarEmpresas(@RequestParam Long idCliente){
        // Llama al método exportarAExcel para crear el archivo
        String newFilePath = FilesPath.ABSOLUTE_PATH.toString() + "Formato_importar_Empresas_modificado.xlsx";
        empresaService.exportarAExcel(newFilePath, idCliente);

        // Prepara el archivo para la descarga
        File file = new File(newFilePath);
        FileSystemResource resource = new FileSystemResource(file);

        // Establecer los headers para la descarga
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Empresas Luca.xlsx");
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);

        // Retornar la respuesta de descarga
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    /**
     * Importa todas las empresas validas a partir del archivo (Hoja de Exce) que se le proporciona.
     * @param file - Archivo que contiene la información.
     */
    @PostMapping("/importar-empresas")
    public ResponseEntity<?> importarEmpresasDesdeExcel(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null || !fileName.endsWith(".xlsx")) {
                return ResponseEntity.badRequest().body("2");
            }
            return ResponseEntity.ok().body(empresaService.leerDeExcel(file.getInputStream()).toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Método para actualizar una empresa por medio de su id.
     * @param request Contiene el idEmpresa y estatus que se usan para buscar y actualizar una empresa.
     * @return
     */
    @PutMapping ("/actualizar-estatus-empresa")
    public ResponseEntity<?> actualizarEstatusEmpresa(@RequestBody String request){
        Map<String, Object> body = empresaService.actualizarEstatusEmpresa(request);

        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

}