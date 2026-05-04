package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers.identificaciondexml;

import lombok.extern.slf4j.Slf4j;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.SolicitudCrearBotDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.generacionarchivos.ArchivosDetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.generacionarchivos.GenerarArchivoPDF;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml.CFDIService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml.ConexionSAT;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Slf4j
@RestController
@RequestMapping( "/fch-luca/cfdi" )
public class AdministradorDeCFDIs {

    private final CFDIService cfdiServ;
    private final ConexionSAT conexionSATServ;
    private final EmpresaRepository empresaRepo;
    private final GenerarArchivoPDF generarArchivoPDF;
    private final ArchivosDetallesXML archivosDetallesXML;
    private final DatosCFDIXMLRepository datosCFDIXMLRepo;

    Logger logger = Logger.getLogger(AdministradorDeCFDIs.class.getName());

    public static final String STREAM = "stream";
    public static final String FILE_NAME = "fileName";
    public static final String CONTENT_TYPE = "contentType";
    public static final String ATTACHMENT = "attachment; filename=\"";

    public AdministradorDeCFDIs(CFDIService cfdiServ, ConexionSAT conexionSATServ,
                                EmpresaRepository empresaRepo, GenerarArchivoPDF generarArchivoPDF,
                                ArchivosDetallesXML archivosDetallesXML,
                                DatosCFDIXMLRepository datosCFDIXMLRepo) {
        this.cfdiServ = cfdiServ;
        this.conexionSATServ = conexionSATServ;
        this.empresaRepo = empresaRepo;
        this.generarArchivoPDF = generarArchivoPDF;
        this.archivosDetallesXML = archivosDetallesXML;
        this.datosCFDIXMLRepo = datosCFDIXMLRepo;
    }

    /**
     * Endpoint para validar un certificado (.cer) antes de subirlo.
     */
    @PostMapping("/validar-certificado")
    public ResponseEntity<?> validarCertificado(@RequestParam("certificado") MultipartFile certificado) {
        try {
            if (certificado == null || !StringUtils.hasText(certificado.getOriginalFilename())){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                        "Debe seleccionar el archivo .cer para continuar."));
            }
            String name = certificado.getOriginalFilename();
            if(name == null || name.isEmpty()){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                        "Debe seleccionar el archivo .cer para continuar."));
            }
            if(!name.endsWith(EXTENSION_CER)){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE,
                        "Cargue un archivo con extensión .cer"));
            }
            return ResponseEntity.ok(Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Archivo Valido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al validar certificado", e);
            return ResponseEntity.status(500).body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,
                    "Error interno en la validación."));
        }
    }

    /**
     * Endpoint para validar una llave (.key) antes de subirlo.
     */
    @PostMapping("/validar-key")
    public ResponseEntity<?> validarLlave(@RequestParam("llave") MultipartFile llave) {
        try {
            if (llave == null || !StringUtils.hasText(llave.getOriginalFilename())){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                        "Debe seleccionar el archivo .key para continuar."));
            }
            String name = llave.getOriginalFilename();
            if(name == null || name.isEmpty()){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                        "Debe seleccionar el archivo .key para continuar."));
            }
            if(!name.endsWith(EXTENSION_KEY)){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE,
                        "Cargue un archivo con extensión .key"));
            }
            return ResponseEntity.ok(Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Archivo Valido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al validar llave", e);
            return ResponseEntity.status(500).body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, "Error interno en la validación."));
        }
    }


    /**
     * Verificamos que existan las credenciales del SAT del usuario actual (.cer y .key).
     */
    @GetMapping("/validar-credenciales")
    public ResponseEntity<?> existenCredencialesSAT(@RequestParam(value = "idEmpresa", required = false) Integer idEmpresa,
                                                    @RequestParam(value = "rfcEmpresa", required = false) String rfcEmpresa) {
        Map<String,Object> body = new HashMap<>();
        try {
            body = conexionSATServ.buscarCredenciales(idEmpresa, rfcEmpresa);

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.status(500).body(body);
        }
    }

    /**
     * Endpoint para subir credenciales del SAT (.key y .cer).
     */
    @PostMapping("/subir-credenciales")
    public ResponseEntity<?> ingresarCredencialesSAT(@RequestParam("credenciales") MultipartFile[] credenciales,
                                                     @RequestParam(value = "idEmpresa", required = false) Integer idEmpresa,
                                                     @RequestParam(value = "rfcEmpresa", required = false) String rfcEmpresa) {
        try {
            Map<String, Object> response;

            // Mapear archivos a sus respectivas variables
            Map<String, MultipartFile> archivos = Arrays.stream(credenciales)
                    .filter(cred -> cred.getOriginalFilename().endsWith(EXTENSION_KEY) ||
                            cred.getOriginalFilename().endsWith(EXTENSION_CER))
                    .collect(Collectors.toMap(
                            cred -> cred.getOriginalFilename().endsWith(EXTENSION_KEY) ? EMPRESA_CLAVEPRIVADA
                                    : EMPRESA_CERTIFICADODIGITAL,
                            cred -> cred
                    ));
            // Validaciones para que se conserve la integridad.
            response = validarArchivosDeCredencialesSAT(credenciales, archivos);

            if(!response.isEmpty()) return ResponseEntity.badRequest().body(response);

            // Procesar credenciales con el servicio de conexión SAT
            response = conexionSATServ.subirCredenciales(
                    archivos.get(EMPRESA_CLAVEPRIVADA).getInputStream(),
                    archivos.get(EMPRESA_CERTIFICADODIGITAL).getInputStream(),
                    idEmpresa,
                    rfcEmpresa
            );

            if(!response.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
                return ResponseEntity.badRequest().body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Se encarga de revisar los archivos para saber si son los correctos y avanzar en el proceso.
     * @param credenciales Lista de archivos.
     * @param archivos Lista filtrada de archivos.
     */
    private Map<String, Object> validarArchivosDeCredencialesSAT(MultipartFile[] credenciales,
                                                                 Map<String, MultipartFile> archivos) {
        // Validar que se reciban exactamente dos archivos
        if (credenciales == null || credenciales.length != 2) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                    "Se requieren exactamente dos archivos (.key y .cer).");
        }

        // Validar que ambos archivos hayan sido proporcionados
        if (!archivos.containsKey(EMPRESA_CLAVEPRIVADA) || !archivos.containsKey(EMPRESA_CERTIFICADODIGITAL)) {
            return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, "Se requieren archivos con extensión .key y .cer.");
        }
        return Map.of();
    }

    /**
     * Permite leer los archivos y filtrarlos para solo dejar los XML de CFDIs validos.
     * @param files Archivos a subir.
     */
    @PostMapping("/subir-cfdi")
    public ResponseEntity<?> subirCFDI(@RequestParam("files") MultipartFile[] files,
                                       @RequestParam(CADENA_MONTH) String month, @RequestParam(CADENA_YEAR) String year) {
        Map<String, Object> respuesta = new HashMap<>();
        // Realizar validación del bot antes de continuar
        Map<String, Object> validacion = conexionSATServ.validacionesBot(true);

        if (!validacion.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(validacion);
        }

        int codigoMonth = ComDatosGen.comprobarCadenasNum10Dig(month);
        int codigoYear = ComDatosGen.comprobarCadenasNum10Dig(year);

        if (files == null || files.length == 0 || files[0].isEmpty()) {
            respuesta.put(KEY_ESTATUS, CODIGO_VACIO);
            respuesta.put(KEY_MENSAJE, MENSAJE_ERROR_RECIBIRARCHIVOS);
            return ResponseEntity.badRequest().body(respuesta);
        }

        if(codigoMonth != CODIGO_EXITO){
            respuesta.put(KEY_ESTATUS, codigoMonth);
            respuesta.put(KEY_MENSAJE, MENSAJE_ERROR_PERIODO);
            return ResponseEntity.badRequest().body(respuesta);
        }

        if(codigoYear != CODIGO_EXITO){
            respuesta.put(KEY_ESTATUS, codigoYear);
            respuesta.put(KEY_MENSAJE, MENSAJE_ERROR_EJERCICIO);
            return ResponseEntity.badRequest().body(respuesta);
        }

        SolicitudCrearBotDTO solicitud = new SolicitudCrearBotDTO(month, year, TenantContext.getCurrentRfc());
        cfdiServ.subirMultiplesCFDIs(files, null, solicitud, null);
        return ResponseEntity.ok(Map.of(KEY_ESTATUS, CODIGO_EXITO));
    }

    /**
     * Permite extraer archivos de un ZIP y filtrarlos para solo dejar los XML de CFDI válidos.
     * @param zipFile Archivo de tipo ZIP.
     */
    @PostMapping("/subir-cfdi-zip")
    public ResponseEntity<?> subirCFDIDesdeZip(@RequestParam("file") MultipartFile zipFile,
                                               @RequestParam(CADENA_MONTH) String month,
                                               @RequestParam(CADENA_YEAR) String year) {
        Map<String, Object> body = new HashMap<>();

        // Realizar validación del bot antes de continuar
        Map<String, Object> validacion = conexionSATServ.validacionesBot(true);

        if (!validacion.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(validacion);
        }
        String name = zipFile.getOriginalFilename();

        if (zipFile.isEmpty()) {
            body.put(KEY_ESTATUS, MENSAJE_ERROR_RECIBIRARCHIVOS);
            return ResponseEntity.badRequest().body(body);
        }

        if (name != null &&!name.endsWith(EXTENSION_ZIP)) {
            body.put(KEY_ESTATUS, CODIGO_SNFORMATO);
            body.put(KEY_MENSAJE, "El archivo <strong>" + name + "</strong> no es de tipo '<strong>ZIP</strong>'.");
            return ResponseEntity.badRequest().body(body);
        }

        if(month == null || month.isEmpty()){
            body.put(KEY_ESTATUS, CODIGO_VACIO);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERIODO);
            return ResponseEntity.badRequest().body(body);
        }

        if(year == null || year.isEmpty()){
            body.put(KEY_ESTATUS, CODIGO_VACIO);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_EJERCICIO);
            return ResponseEntity.badRequest().body(body);
        }
        try {
            List<File> extractedFiles = unzip(zipFile);
            if(extractedFiles.isEmpty()){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_ERROR,
                        MENSAJE_ERROR_CARACTERESESPECIALES));
            }

            SolicitudCrearBotDTO solicitud = new SolicitudCrearBotDTO(month, year, TenantContext.getCurrentRfc());
            cfdiServ.subirMultiplesCFDIs(null, extractedFiles, solicitud, null);
            return ResponseEntity.ok(Map.of(KEY_ESTATUS, CODIGO_EXITO));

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
        Path tempDir = Files.createTempDirectory("uploaded_cfdi");

        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path resolved = tempDir.resolve(entry.getName()).normalize();
                if (!resolved.startsWith(tempDir)) {
                    logger.warning("Zip slip rechazado: " + entry.getName());
                    continue;
                }
                File newFile = resolved.toFile();
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                    continue;
                }
                if (newFile.getParentFile() != null && !newFile.getParentFile().exists()) {
                    newFile.getParentFile().mkdirs();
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
        } catch (IllegalArgumentException e) {
            logger.severe(MENSAJE_ERROR_CARACTERESESPECIALES);
            return Collections.emptyList();
        }
        return extractedFiles;
    }

    /**
     * Se encarga de verificar que se pueda ejecutar el bot correctamente.
     */
    @GetMapping("/validar-bot")
    public ResponseEntity<Map<String, Object>> validarBot(@RequestParam boolean isZIP){
        Map<String, Object> respuesta = conexionSATServ.validacionesBot(isZIP);
        if(respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
            return ResponseEntity.ok(respuesta);
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
    }

    /**
     * Se encarga de crear el bot si cumple las validaciones.
     * @param solicitud Parámetros recibidos.
     */
    @PostMapping("/usar-bot")
    public ResponseEntity<?> activarBot(@RequestBody SolicitudCrearBotDTO solicitud) {
        Map<String, Object> respuesta = new HashMap<>();
        solicitud.setRfc(TenantContext.getCurrentRfc());

        // Realizar validación del bot antes de continuar
        Map<String, Object> validacion = conexionSATServ.validacionesBot(false); // Valida que no haya un bot activo en la empresa actual

        if (!validacion.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(validacion);
        }

        try {
            // Obtener rutas de certificados y llaves
            String rutaKey = empresaRepo.obtenerRutaLlave(solicitud.getRfc().toUpperCase());
            String rutaCert = empresaRepo.obtenerRutaCertificado(solicitud.getRfc().toUpperCase());

            // Crear el bot y obtener la respuesta
            respuesta = conexionSATServ.botPortalSAT(rutaCert, rutaKey, solicitud);

            if (!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
            }

            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            logger.log(Level.SEVERE, String.format("Error al cargar datos al bot: %s", e.getMessage()), e);
            respuesta.put(KEY_ERROR, e.getMessage());
            respuesta.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }

    /**
     * Permite detener un bot que se encuentre descargando CFDI, debido a que solo se puede tener un bot por empresa
     * no es necesario indicarles el bot, ya que en automático el sistema ya sabe cuál bot debe detener.
     */
    @PostMapping("/detener-bot")
    public ResponseEntity<?> detenerBot() {
        Map<String, Object> respuesta = conexionSATServ.detenerBot();

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }

        return ResponseEntity.ok(respuesta);
    }

    /**
     * Permite detener un bot que se encuentre subiendo CFDI, debido a que solo se puede tener un bot por empresa no
     * es necesario indicarles el bot, ya que en automático el sistema ya sabe cuál bot debe detener.
     */
    @PostMapping("/detener-subida")
    public ResponseEntity<?> detenerSubida() {
        Map<String, Object> respuesta = conexionSATServ.detenerHiloPorId();

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Endpoint que revisa si hay algún mensaje de error pendiente o un bot activo
     * para el usuario y fechas proporcionadas.
     *
     * @param month Mes de interés
     * @param year Año de interés
     * @return Respuesta según el estado encontrado:
     *         - 200 OK si hay mensaje o bot activo.
     *         - 500 si no hay mensaje ni bot en esas fechas.
     */
    @GetMapping("/obtener-mensaje")
    public ResponseEntity<?> revisarMensajeErrorBot(@RequestParam(CADENA_MONTH) String month,
                                                    @RequestParam(CADENA_YEAR) String year) {
        Map<String, Object> respuesta = conexionSATServ.existeMensajeErrorBot(month, year);

        // Si no hay coincidencias (ni bot ni mensaje), devolver error 500
        if (respuesta.get(KEY_ESTATUS).equals(CODIGO_SNCOINCIDENCIAS)) {
            return ResponseEntity.status(HttpStatus.OK).body(respuesta);
        }

        // Si hay mensaje de error o un bot activo, devolver 200 OK
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Nos permite consultar el porcentaje de avance que lleva el proceso de subida del bot creado.
     */
    @GetMapping("/seguimiento-subida")
    public ResponseEntity<?> revisarProcesoSubida() {
        Map<String, Object> respuesta = conexionSATServ.seguirProceso(false);

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Nos permite consulta el porcentaje de avance que lleva el proceso de descarga del bot creado.
     */
    @GetMapping("/seguimiento-descarga")
    public ResponseEntity<?> revisarProcesoDescarga() {
        Map<String, Object> respuesta = conexionSATServ.seguirProceso(true);

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Obtiene en caso de existir el resultado que se guarda cuando se termina el proceso de subida.
     */
    @GetMapping("/obtener-resultado")
    public ResponseEntity<Object> revisarResultado(@RequestParam("resultsByEndProcess") boolean resultsByEndProcess) {
        try{
            return ResponseEntity.ok(conexionSATServ.existeResultado(resultsByEndProcess));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Metodo que permite borrar los resultados de la descarga o subida de los CFDI, en caso de existir.
     * @return retorna un estatus de exito o un estatus de error en caso de que algo falle.
     */
    @DeleteMapping("/borrar-resultado")
    public ResponseEntity<?> borrarResultado() {
        try{
            return ResponseEntity.ok(conexionSATServ.eliminarResultados());
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Metodo que lee los archivos recién descargados y subidos por el usuario o el bot para generar reportes de incidencias de los CFDI.
     * El usuario tiene la opción de descargar el reporte de uno o varios archivos en formato PDF, Excel o TXT.
     *
     * Estas incidencias son las que salen despeus de subir a la DB xml
     *
     * @param tipoReporte El tipo de reporte a generar, este puede ser:
     *                    1: PDF
     *                    2: Excel
     *                    3: TXT
     * @return retorna el reporte en un archivo PDF, Excel o TXT según el tipo de reporte seleccionado
     */
    @GetMapping("/descargar-incidencias")
    public ResponseEntity<?> descargarIncidencias(@RequestParam Integer tipoReporte) {
        try {
            Map<String, Object> incidenciasData = generarArchivoPDF.obtenerIncidencias(false);
            if(incidenciasData == null) {
                Map<String, Object> respuesta = new HashMap<>();
                respuesta.put(KEY_ESTATUS, MENSAJE_ERROR_SIN_INCIDENCIAS);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
            }
            switch (tipoReporte) {
                case 1: {
                    byte[] pdfBytes = generarArchivoPDF.generarIncidenciasPDF(false, null, null, null);
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_PDF);
                    String fileName = "ReporteXML_" + TenantContext.getCurrentRfc() + ".pdf";
                    headers.setContentDispositionFormData(HEADER_ATTACHMENT, fileName);
                    headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

                    return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
                }
                case 2:{
                    Map<String, Object> resultado = archivosDetallesXML.generarTipoReporteIncidenciasExcel(incidenciasData);

                    if (resultado == null) return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

                    ByteArrayInputStream stream = (ByteArrayInputStream) resultado.get(STREAM);
                    String fileName = (String) resultado.get(FILE_NAME);
                    MediaType contentType = (MediaType) resultado.get(CONTENT_TYPE);

                    InputStreamResource resource = new InputStreamResource(stream);

                    HttpHeaders headers = new HttpHeaders();
                    headers.add(HttpHeaders.CONTENT_DISPOSITION, ATTACHMENT + fileName + "\"");

                    return ResponseEntity.ok()
                            .headers(headers)
                            .contentType(contentType)
                            .body(resource);

                }

                case 3:{
                    ByteArrayInputStream txtBytes = archivosDetallesXML.generarReporteIncidenciasTXT(incidenciasData);
                    if (txtBytes == null) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                    }
                    // Convertir ByteArrayInputStream a byte[]
                    byte[] txtByteArray = new byte[txtBytes.available()];
                    int bytesRead = txtBytes.read(txtByteArray);
                    if (bytesRead != txtByteArray.length) throw new IOException(MENSAJE_ERROR_LEER_INPUT_STREAM);

                    HttpHeaders headers = new HttpHeaders();
                    String fileName = "ReporteXML_" + TenantContext.getCurrentRfc() + EXTENSION_TXT;
                    headers.setContentDispositionFormData(HEADER_ATTACHMENT, fileName);

                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION, HEADER_ATTACHMENT_FILENAME + fileName + "\"")
                            .contentType(MediaType.parseMediaType("text/plain"))
                            .body(txtByteArray);

                }
                default: return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, String.format("Error generating report: %s", e.getMessage()));
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Metodo que genera el nombre del archivo de reporte de incidencias.
     * @param incidenciasData es el mapa que contiene los datos de las incidencias
     * @param filename es el nombre del archivo del cual se generará el reporte
     * @param x es la extension del archivo del cual se generara el reporte
     * @return retorna un String con el nombre que tendra el reporte
     */
    private static String generarNombreArchivos(Map<String, Object> incidenciasData, String filename, String x) {
        Set<String> archivosUnicos = (Set<String>) incidenciasData.get("archivo");
        if (archivosUnicos != null && archivosUnicos.size() == 1) {
            String singleFileName = archivosUnicos.iterator().next();
            String serieFolio = singleFileName.replace(".xml", "");
            filename = "ReporteXML_" + serieFolio + x;
        }
        return filename;
    }

    @GetMapping("/consultar-incidencias-xml")
    public ResponseEntity<?> obtenerIncidencias(@RequestParam(required = false) Integer idDetalleXML, String periodo, String ejercicio){
        try{
            Map<String, Object> incidenciasData = generarArchivoPDF.obtenerIncidenciasArchivosGuardados(idDetalleXML, periodo, ejercicio, 0);
            if(incidenciasData == null)
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(KEY_ESTATUS, "No se encontraron incidencias"));
            List<String> listaIncidencias = generarArchivoPDF.formatearIncicencias((List<Map<String, Object>>) incidenciasData.get("Incidencia"));
            incidenciasData.clear();
            incidenciasData.put("listaIncidencias", listaIncidencias);

            return ResponseEntity.ok().body(incidenciasData);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Metodo que lee los archivos subidos por el usuario o por el bot, guardados en la base de datos y el servidor para generar reportes de incidencias de los CFDI.
     * El usuario tiene la opción de descargar el reporte de uno o varios archivos en formato PDF, Excel o TXT.
     * @param idDetalleXML Solicíta al usuario el ID de un detalle de XML para poder consultar el archivo y leer sus incidencias.
     * @param periodo Es el mes al cual pertenece el CFDI
     * @param ejercicio Es el año al cual pertenece el CFDI
     * @param tipoReporte El tipo de reporte a generar, este puede ser:
     *                    1: PDF
     *                    2: Excel
     *                    3: TXT
     * @return retorna el reporte en un archivo PDF, Excel o TXT según el tipo de reporte seleccionado
     */
    @GetMapping("/descargar-incidencias_archivos_guardados")
    public ResponseEntity<?> descargarIncidencias(@RequestParam(required = false) Integer idDetalleXML, String periodo, String ejercicio, int tipoReporte) {
        try {
            Map<String, Object> incidenciasData = generarArchivoPDF.obtenerIncidenciasArchivosGuardados(idDetalleXML, periodo, ejercicio, tipoReporte);
            if(incidenciasData == null)
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(KEY_ESTATUS, "No se encontraron incidencias"));
            String serieFolio = datosCFDIXMLRepo.obtenerSerieFolio(idDetalleXML);

            switch (tipoReporte) {
                case 1: {
                    byte[] pdfBytes = generarArchivoPDF.generarIncidenciasPDF(true, periodo, ejercicio, idDetalleXML);
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_PDF);
                    String fileName = NOMBRE_ARCHIVO_REPORTE + serieFolio + EXTENSION_PDF;
                    headers.setContentDispositionFormData(HEADER_ATTACHMENT, fileName);
                    headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
                    return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
                }
                case 2:{
                    Map<String, Object> resultado = archivosDetallesXML.generarTipoReporteIncidenciasExcel(incidenciasData);

                    if (resultado == null) return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

                    ByteArrayInputStream stream = (ByteArrayInputStream) resultado.get(STREAM);
                    String fileName = NOMBRE_ARCHIVO_REPORTE + serieFolio + EXTENSION_PDF;
                    MediaType contentType = (MediaType) resultado.get(CONTENT_TYPE);

                    // Convertir ByteArrayInputStream a byte[]
                    InputStreamResource resource = new InputStreamResource(stream);

                    HttpHeaders headers = new HttpHeaders();
                    headers.add(HttpHeaders.CONTENT_DISPOSITION, ATTACHMENT + fileName + "\"");
                    headers.setContentDispositionFormData(HEADER_ATTACHMENT_FILENAME, fileName);
                    return ResponseEntity.ok()
                            .headers(headers)
                            .contentType(contentType)
                            .body(resource);
                }
                case 3:{
                    ByteArrayInputStream txtBytes = archivosDetallesXML.generarReporteIncidenciasTXT(incidenciasData);
                    if (txtBytes == null) return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

                    // Convertir ByteArrayInputStream a byte[]
                    byte[] txtByteArray = new byte[txtBytes.available()];
                    int bytesRead = txtBytes.read(txtByteArray);
                    if (bytesRead != txtByteArray.length) throw new IOException(MENSAJE_ERROR_LEER_INPUT_STREAM);
                    HttpHeaders headers = new HttpHeaders();
                    String fileName = NOMBRE_ARCHIVO_REPORTE + serieFolio + EXTENSION_PDF;
                    headers.setContentDispositionFormData(HEADER_ATTACHMENT, fileName);
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION, HEADER_ATTACHMENT_FILENAME + fileName + "\"")
                            .contentType(MediaType.parseMediaType("text/plain"))
                            .body(txtByteArray);

                }
                default: return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, String.format("Error generating report: %s", e.getMessage()));
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * Endpoint para generar un reporte de todas las incidencias de la fecha seleccionada
     * @param periodo mes
     * @param ejercicio año
     * @return xlsx o zip
     */
    @GetMapping("/exportar-incidencias-todos-xml")
    public ResponseEntity<?> exportarIncidenciasTodosXml(
            @RequestParam("periodo") String periodo,
            @RequestParam("ejercicio") String ejercicio) {
        try {
            Map<String, Object> incidenciasData =
                    generarArchivoPDF.obtenerIncidenciasEjercicioPeriodo(periodo, ejercicio);

            if (incidenciasData == null) {
                return ResponseEntity.badRequest().body(
                        Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE, "No se encontraron incidencias")
                );
            }

            Object valArchivos = incidenciasData.get(CADENA_ARCHIVO);
            Object valIncidencias = incidenciasData.get(CADENA_INCIDENCIA);

            if ("Vacio".equals(valArchivos) || "Vacio".equals(valIncidencias)) {
                return ResponseEntity.badRequest().body(
                        Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE, "No se encontraron incidencias")
                );
            }

            Map<String, Object> resultado =
                    archivosDetallesXML.generarTipoReporteIncidenciasExcelAgrupado(incidenciasData);

            if (resultado == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                        Map.of(KEY_ESTATUS, 500, KEY_MENSAJE, "No fue posible generar el reporte")
                );
            }

            ByteArrayInputStream stream = (ByteArrayInputStream) resultado.get(STREAM);
            String fileName = (String) resultado.get(FILE_NAME);
            MediaType contentType = (MediaType) resultado.get(CONTENT_TYPE);

            InputStreamResource resource = new InputStreamResource(stream);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentDispositionFormData("attachment", fileName);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(contentType)
                    .body(resource);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error generating excel report", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of(KEY_ESTATUS, 500, KEY_MENSAJE, "Error interno al generar el reporte")
            );
        }
    }

    @PostMapping("/obtener-xml-descargados")
    public ResponseEntity<byte[]> descargarXML(@RequestBody SolicitudCrearBotDTO solicitud) {
        String rutaCFDIsSAT = FilesPath.controlDeCarpetaDescargaMasiva(solicitud.getRfc().toUpperCase(), true);
        File carpeta = new File(rutaCFDIsSAT);
        List<File> cfdisDescargados = conexionSATServ.obtenerArchivosDesdeCarpeta(carpeta);

        byte[] zip = conexionSATServ.downloadCFDIS(cfdisDescargados);

        String nombreZip = getNombreZip(solicitud);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,   ATTACHMENT + nombreZip + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(zip);
    }



    /**
     * Aqui se hace uso de los servicios web del SAT por medio de solicitudes SOAP, es completamente funcional
     *  sin embargo, solo es la estructura base, así que le hace falta darle un formato más modular para que se adapte al
     *  sistema, del mismo modo solicita muchos parametros ya que esta desarrollado para hacer pruebas, actualmente hay
     *  partes comentadas para evitar hacer solicitudes y solo deje la autenticación, verificación y descarga.
     *  NOTA: Recomiendo que antes de mover algo te informes sobre este manejo de solicitudes ya que si se hace un uso
     *  incorrecto podría causar penitencias por parte del SAT, así que se debe interactuar con precaución.
     * @param certificado Archivo .pfx que es la combinación de los archivos .cer y .key.
     * @param password Contraseña asignada al .pfx para decifrarlo.
     * @param rfc RFC del interesado.
     * @param inicio Fecha desde la que se consultaran los CFDIs.
     * @param fin Fechas final la cual limitara la consulta de los CFDIs.
     * @param idSolicitud Identificador de una solicitud hecha anteriormente, para saltarnos ese paso y testear la
     *                    verificación.
     * @param idPaquete Identificador de un paquete proveniente de una verificación ya hecha, para testear la descarga.
     * @param tokenAux Token de autenticación previamente solicitado para reutilizarlo y no estar generando uno sin
     *                 necesidad.
     */
//    @PostMapping("/cliente-soap-sat")
//    public ResponseEntity<?> conexionSAT(@RequestParam("certificado") MultipartFile certificado,
//                                         @RequestParam("password") String password, @RequestParam("rfc") String rfc,
//                                         @RequestParam("inicio") String inicio, @RequestParam("fin") String fin,
//                                         @RequestParam("idSolicitud") String idSolicitud, @RequestParam("idPaquete") String idPaquete,
//                                         @RequestParam("tokenAux") String tokenAux) {
//        Map<String, Object> body = new HashMap<>();
//        try {
////            JSONObject json = new JSONObject(datos);
////
////            String password = json.getString("psw");
////            String rfc = json.getString("rfc");
////            LocalDate inicio = LocalDate.parse(json.getString("inicio"));
////            LocalDate fin = LocalDate.parse(json.getString("fin"));
//
//            borrarActivarDebuggers();
//
////            borrarSinStubs(certificado);
//
//            // Cargar el archivo PFX en el KeyStore
//            KeyStore keyStore = KeyStore.getInstance("PKCS12");
//            String alias = obtenerAliasDelPFX(certificado, password, keyStore);
//
//            // Extraer clave privada y certificado
//            PrivateKey privateKey = (PrivateKey) keyStore.getKey(alias, password.toCharArray());
//            X509Certificate certificate = (X509Certificate) keyStore.getCertificate(alias);
//            String certBase64 = Base64.getEncoder().encodeToString(certificate.getEncoded());
//
//            String token = conexionSATServ.obtenerToken(certBase64, privateKey);
//            body.put("Token: ", token);
//
////            Map<String, Object> respuestaSolicitud = conexionSATServ.hacerSolicitud(certificate, privateKey, LocalDate.parse(inicio),
////                    LocalDate.parse(fin), token, rfc);
////
////            body.put("Solicitud.Estatus: ", respuestaSolicitud.get("Estatus"));
////            body.put("Solicitus.ID: ", respuestaSolicitud.get("IdSolicitud"));
////            body.put("Solicitud.Mensaje: ", respuestaSolicitud.get("Mensaje"));
////
////            if(!respuestaSolicitud.get("IdSolicitud").equals("null")) {
//                Map<String, Object> respuestaVerificacion = conexionSATServ.hacerVerificacion(certificate, privateKey,
//                        idSolicitud, token, rfc);
//
//                body.put("Verificacion.Estatus: ", respuestaVerificacion.get("Estatus"));
//                body.put("Verificacion.EstadoSolicitud: ", respuestaVerificacion.get("Estado"));
//                body.put("Verificacion.CodigoEstadoSolicitud: ", respuestaVerificacion.get("CodigoEstado"));
//                body.put("Verificacion.NumeroDeCFDIs: ", respuestaVerificacion.get("NumCFDIs"));
//                body.put("Verificacion.Mensaje: ", respuestaVerificacion.get("Mensaje"));
//                body.put("Verificacion.IdsPaquetes: ", respuestaVerificacion.get("IdsPaquetes"));
//
//                List<String> idsPaquetes = (List<String>) respuestaVerificacion.get("IdsPaquetes");
//
//            if(idsPaquetes.size() > 0) {
//                Map<String, Object> respuestaDescarga = conexionSATServ.hacerDescarga(certificate, privateKey,
//                        idsPaquetes.get(0), token, rfc);
//
//                body.put("Descarga.Estatus: ", respuestaDescarga.get("Estatus"));
//                body.put("Descarga.CodigoEstado: ", respuestaDescarga.get("CodigoEstado"));
//                body.put("Descarga.Mensaje: ", respuestaDescarga.get("Mensaje"));
//            }
//            }
//
//            return ResponseEntity.ok(body);
//
//        } catch (Exception e) {
//            logger.log(Level.SEVERE, "Error en autenticación SAT: " + e.getMessage(), e);
//            body.put("Error en autenticación SAT: ", e.getMessage());
//            return ResponseEntity.status(500).body(body);
//        }
//    }

//    /**
//     * Se encarga de descifrar el archivo PFX para obtener el Alias.
//     * @param certificado Archivo pfx.
//     * @param password Contraseña para poder manipular el archivo.
//     * @param keyStore Objeto para desencriptar el archivo.
//     */
//    private static String obtenerAliasDelPFX(MultipartFile certificado, String password, KeyStore keyStore) throws IOException, NoSuchAlgorithmException, CertificateException, KeyStoreException {
//        try (InputStream pfxInputStream = certificado.getInputStream()) {
//            keyStore.load(pfxInputStream, password.toCharArray());
//        }
//
//        // Obtener alias correcto del certificado
//        String alias = null;
//        for (Enumeration<String> e = keyStore.aliases(); e.hasMoreElements(); ) {
//            String currentAlias = e.nextElement();
//            if (keyStore.isKeyEntry(currentAlias)) {  // Solo entradas con clave privada
//                alias = currentAlias;
//                break;
//            }
//        }
//        if (alias == null) {
//            throw new RuntimeException("No se encontró un alias válido en el archivo PFX.");
//        }
//        return alias;
//    }

//    /**
//     * Hacemos uso de un proyecto de git adaptado aqui para probar las Apis y saber que funcionen como se espera,
//     *  lo ideal sería cuando la implementación propia este finalizada se elimine.
//     * @param certificado Archivo .pfx.
//     */
//    private static void borrarSinStubs(MultipartFile certificado) throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException, UnrecoverableKeyException, SignatureException, InvalidKeyException {
//        String token;
//        Main mn = new Main();
//        mn.setCertificate(mn.getCertificate(certificado.getInputStream()));
//        mn.setPrivateKey(mn.getPrivateKey(certificado.getInputStream()));
//
//        // Get Token
//        token = "WRAP access_token=\"" + mn.decodeValue(mn.getToken()) + "\"";
//        System.out.println("Token: " + token);
//        String id = mn.getRequest(token);
//        System.out.println("ID: " + id);
//        String idP = mn.getVerifyRequest(token, id);
//        System.out.println("ID Pack: " + idP);
//        System.out.println("Descarga: " + mn.getDownload(token, idP));
//    }

//    /**
//     * Nos ayuda a visualizar las solicitudes y despuestas SOAP, para darles seguimiento, sin embargo cuando ya este
//     *  finalizada la implementación podría borrarse.
//     */
//    private static void borrarActivarDebuggers() {
//        // Activar logs para depuración
//        System.setProperty("com.sun.xml.ws.transport.http.HttpAdapter.dumpThreshold", "9999999");
//        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");
//        System.setProperty("com.sun.xml.internal.ws.transport.http.client.HttpTransportPipe.dump", "true");
//        System.setProperty("com.sun.xml.ws.transport.http.HttpAdapter.dump", "true");
//        System.setProperty("com.sun.xml.internal.ws.transport.http.HttpAdapter.dump", "true");
//        System.setProperty("com.sun.xml.ws.handler.dump", "true");
//        System.setProperty("com.sun.xml.internal.ws.handler.dump", "true");
//        System.setProperty("java.util.logging.ConsoleHandler.level", "ALL");
//        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.level", "ALL");
//        System.setProperty("com.sun.xml.internal.ws.transport.http.client.HttpTransportPipe.level", "ALL");
//
//    }

    /* Obtiene el nombre para el ZIP de los XML */
    private String getNombreZip(SolicitudCrearBotDTO solicitud) {
        int year = Integer.parseInt(solicitud.getYear());
        int month = Integer.parseInt(solicitud.getMonth());
        int diaInicio = Integer.parseInt(solicitud.getDiaInicio());
        int diaFin = Integer.parseInt(solicitud.getDiaFin());

        LocalDate fechaInicio = LocalDate.of(year, month, diaInicio);
        LocalDate fechaFin = LocalDate.of(year, month, diaFin);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy", new Locale("es", "MX"));
        String inicio = fechaInicio.format(formatter).toUpperCase().replace(".","");
        String fin = fechaFin.format(formatter).toUpperCase().replace(".","");


        return solicitud.getRfc().toUpperCase() + "_"
                + inicio
                + "_"
                + fin
                + ".zip";
    }

}
