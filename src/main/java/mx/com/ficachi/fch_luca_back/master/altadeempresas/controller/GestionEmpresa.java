package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.commons.security.permisos.ConsultaDePermisos;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.ModificacionesBDService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Controller
@RequestMapping ("/fch-luca/gestion-empresas")
public class GestionEmpresa {
    private final EmpresaService empresaService;
    private final ModificacionesBDService modificacionesBDServ;
    private final ConsultaDePermisos consultaDePermisos;

    public GestionEmpresa(EmpresaService empresaService, ModificacionesBDService modificacionesBDServ, ConsultaDePermisos consultaDePermisos) {
        this.empresaService = empresaService;
        this.modificacionesBDServ = modificacionesBDServ;
        this.consultaDePermisos = consultaDePermisos;
    }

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
            @RequestParam String nombreGrupo, @RequestParam int estatus, @RequestParam int numeroPagina) {

        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        try {
            return ResponseEntity.ok().body(
                    empresaService.obtenerEmpresasRegistradas(
                            nombre, nombreComercial, rfc, nombreGrupo,estatus, numeroPagina).getContent());
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Descarga el 11 excel de la plantilla
     * @return descarga la plantilla para cargar empresas vacia
     */
    @GetMapping("/descargar-plantilla")
    public ResponseEntity<?> descargarPlantilla() {
        boolean permisoAcceso =
                consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        String rute = FilesPath.ABSOLUTE_PATH + (File.separator.concat(RUTA_PLANTILLA_EMPRESA).concat(File.separator.concat(RUTA_PLANTILLA_IMPORTAR_EMPRESAS)));
        File plantilla = new File(rute);

        // Depuración: Verificar la ruta del archivo
        logger.log(Level.INFO, "Ruta del archivo: {}", rute);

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
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Exporta todas las empresas del cliente en un documento excel
     * @return descarga un archivo excel con las empresas cargadas en él
     */
    @GetMapping ("/exportar-empresas")
    public ResponseEntity<?> exportarEmpresas(@RequestParam Long idCliente){
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        // Llama al metodo exportarAExcel para crear el archivo
        String newFilePath = FilesPath.ABSOLUTE_PATH + (File.separator.concat(RUTA_PLANTILLA_EMPRESA).concat(File.separator.concat(RUTA_PLANTILLA)));
        empresaService.exportarAExcel(newFilePath);

        // Prepara el archivo para la descarga
        File file = new File(newFilePath);
        FileSystemResource resource = new FileSystemResource(file);

        // Establecer los headers para la descarga
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, PLANTILLA_CABECERADESCARGAARCHIVOCLIENTE);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);

        // Retornar la respuesta de descarga
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    /**
     * Importa todas las empresas válidas a partir del archivo (Hoja de Excel) que se le proporciona.
     * @param file - Archivo que contiene la información.
     */
    @PostMapping("/importar-empresas")
    public ResponseEntity<?> importarEmpresasDesdeExcel(@RequestParam("file") MultipartFile file) {
    boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null || !fileName.endsWith(EXTENSION_XLSX)) {
                return ResponseEntity.badRequest().body("2");
            }
            return ResponseEntity.ok().body(empresaService.leerDeExcel(file.getInputStream()).toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Metodo para actualizar una empresa por medio de su id.
     * @param request Contiene el idEmpresa y estatus que se usan para buscar y actualizar una empresa.
     */
    @PutMapping ("/actualizar-estatus-empresa")
    public ResponseEntity<?> actualizarEstatusEmpresa(@RequestBody String request){
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_ELIMINAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        Map<String, Object> body = empresaService.actualizarEstatusEmpresa(request);

        if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Metodo para saber si existe algún registro respecto al archivo SQL para crear BD y en caso de ser así cuál es su
     *  nombre.
     */
    @GetMapping ("/obtener-ultimo-registro-sql")
    public ResponseEntity<?> obtenerNombreArchivoSQL(){

        Map<String, Object> body = modificacionesBDServ.existeAlgunRegistro();

        if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Se encarga de validar el archivo sql que se usa para generar las BD de las empresas y subirlo al servidor.
     * @param sql Archivo a subir.
     */
    @PostMapping("/subir-sql")
    public ResponseEntity<?> ingresarArchivoSQL(@RequestParam("sql") MultipartFile sql, HttpServletRequest request) {

        boolean permisoAcceso =
                consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        Map<String, Object> response;
        try {
            // Obtener la IP del cliente
            String clientIp = request.getRemoteAddr();

            if (sql == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body( Map.of(KEY_ESTATUS, CODIGO_VACIO));
            }
            String fileName = sql.getOriginalFilename();
            if(fileName == null || fileName.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body( Map.of(KEY_ESTATUS, CODIGO_VACIO));
            }

            if(!fileName.endsWith(EXTENSION_SQL)) {
                response = Map.of(KEY_ESTATUS, CODIGO_SNFORMATO);
            } else {
                response = modificacionesBDServ.subirNuevoArchivoSQL(sql.getInputStream(), clientIp);
            }

            if(CODIGO_EXITO == (int) response.get(KEY_ESTATUS)){
                return ResponseEntity.ok(response);
            }

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            response = Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Permite obtener los registros de las modificaciones que ha sufrido el archivo SQL.
     * @param elementos Define la cantidad de elementos que contiene cada página.
     * @param filtroInicio Indica la fecha de inicio de la consulta.
     * @param filtroFinal Indica la fecha final de la consulta.
     * @param pagina Pagina que se desea consultar.
     */
    @GetMapping("/obtener-registros")
    public ResponseEntity<?> obtenerRegisros(@RequestParam int elementos, @RequestParam String filtroInicio,
                                             @RequestParam String filtroFinal, @RequestParam int pagina) {
        boolean permisoAcceso =
                consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(FECHA_ISO8601);

            // Convertimos los strings a LocalDate
            LocalDate lDInicio = LocalDate.parse(filtroInicio, formatter);
            LocalDate lDFinal = LocalDate.parse(filtroFinal, formatter);

            // Convertimos LocalDate a Date con la zona horaria de México
            ZoneId zonaMexico = ZoneId.of(FECHA_ZONA_MEXICO);
            Date inicio = Date.from(lDInicio.atStartOfDay(zonaMexico).toInstant());
            Date fin = Date.from(lDFinal.atTime(23, 59, 59).atZone(zonaMexico).toInstant());

            return ResponseEntity.ok()
                    .body(modificacionesBDServ.obtenerListadoDeModificaciones(elementos, inicio, fin, pagina));
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}