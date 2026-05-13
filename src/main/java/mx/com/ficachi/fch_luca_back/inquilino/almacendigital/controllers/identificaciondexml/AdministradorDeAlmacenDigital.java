package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers.identificaciondexml;

import com.itextpdf.text.DocumentException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.CentroCostoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.IdentificacionXMLConsulta;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.VerificacionMasivaRequestDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.generacionarchivos.ArchivosDetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.generacionarchivos.GenerarArchivoPDF;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml.DetallesXMLService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.PeticionHTTP;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoFormaPagoService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoUsosCFDIService;
import mx.com.ficachi.fch_luca_back.commons.security.permisos.ConsultaDePermisos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping("/fch-luca/almacen-digital")
public class AdministradorDeAlmacenDigital {

    private final DetallesXMLService detallesXMLService;
    private final CatalogoUsosCFDIService catalogoUsosCFDIService;
    private final CatalogoFormaPagoService catalogoFormasPagoService;
    private final ArchivosDetallesXML archivosDetallesXML;
    private final GenerarArchivoPDF generarArchivoPDF;
    private final PeticionHTTP peticionHTTP;
    private final ConsultaDePermisos consultaDePermisos;

    Logger logger = Logger.getLogger(AdministradorDeAlmacenDigital.class.getName());

    @Autowired
    public AdministradorDeAlmacenDigital(DetallesXMLService detallesXMLService,
                                         CatalogoUsosCFDIService catalogoUsosCFDIService, CatalogoFormaPagoService catalogoFormasPagoService,
                                         ArchivosDetallesXML archivosDetallesXML, GenerarArchivoPDF generarArchivoPDF, PeticionHTTP peticionHTTP,
                                         ConsultaDePermisos consultaDePermisos) {
        this.detallesXMLService = detallesXMLService;
        this.catalogoUsosCFDIService = catalogoUsosCFDIService;
        this.catalogoFormasPagoService = catalogoFormasPagoService;
        this.archivosDetallesXML = archivosDetallesXML;
        this.generarArchivoPDF = generarArchivoPDF;
        this.peticionHTTP = peticionHTTP;
        this.consultaDePermisos = consultaDePermisos;
    }

    /**
     * Metodo el cual obtiene la lista paginada de los datos de los xmls
     *
     * @param filtros Es un map con los filtros para la busqueda
     * @return retorna la lista paginada de los detalles de los xml
     */
    @Tag(name = "obtener-lista-xml")
    @Operation(
            summary = "Devuelve la lista de XML de Identificacion de XML",
            description = "Recibe un JSON serializado dentro de un String con filtros como ejercicio, periodo, estatus y page",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "string",
                                    example = "{\"ejercicio\":\"2024\",\"periodo\":\"01\",\"estatus\":5,\"page\":0}"
                            )
                    )
            )
    )
    @PutMapping("/obtener-lista-xml")
    public ResponseEntity<?> obtenerXmls( @RequestBody String filtros,
                                         HttpServletRequest request) {

        try {
            Paginacion<IdentificacionXMLConsulta> consultaCheques = detallesXMLService.obtenerDetallesXMLPaginado(filtros, request);

            return ResponseEntity.ok().body(consultaCheques);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_ERROR,
                    e.getMessage(), KEY_RESULTADO, Collections.emptyList()));
        }
    }

    /**
     * Metodo el cual obtiene los datos de un xml especifico
     * @param idDetalleXML el ID del xml del que se desea obtener sus datos
     * @return retorna los datos del xml en un map
     */
    @Tag(name = "obtener-datos-xml")
    @Operation(
            summary = "Devuelve datos del XML ",
            description = "Recibe un id_dato_cfdi_xml para poder consultar su informacion ",
            parameters = {
                @Parameter(name = "idDetalleXML", description = "id_dato_cfdi_xml", example = "0"),
            }
    )
    @GetMapping("/obtener-datos-xml")
    public ResponseEntity<Map<String, Object>> obtenerDatosXml(@RequestParam Long idDetalleXML) {
        try {
            return ResponseEntity.ok().body(detallesXMLService.obtenerDatosXML(idDetalleXML));
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_ERROR,
                    e.getMessage()));
        }
    }

    /**
     * Muestra la lista de los usos de CFDI con su id para poder utilizarlo como filtro
     *
     * @param filtro filtro por nombre de los usos de CFDI
     * @param pagina pagina la que el usuario consulta
     * @return retorna la lista paginada de los usos de CFDI
     */
    @Tag(name = "filtro-usos-cfdi")
    @Operation(
            summary = "Devuelve la lista del catalogo USOS de CFDI",
            description = "Recibe el filtro y pagina",
            parameters = {
                    @Parameter(name = "filtro", example = "G01"),
                    @Parameter(name = "pagina", example = "0")
            }
    )
    @GetMapping("/filtro-usos-cfdi")
    public ResponseEntity<?> obtenerFiltrosUsosCFDI(@RequestParam(required = false) String filtro,
                                                    @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok().body(catalogoUsosCFDIService.catalogoUsosCFDI(filtro, pagina).getContent());
    }

    /**
     * Muestra la lista de las formas de pago con su id para poder utilizarlo como filtro
     *
     * @param filtro filtro por nombre de las formas de pago
     * @param pagina pagina la que el usuario consulta
     * @return retorna la lista paginada de las formas de pago
     */
    @Tag(name = "obtener-formas-pago")
    @Operation(
            summary = "Devuelve la lista del catalogo FORMA DE PAGO de CFDI",
            description = "Recibe el filtro y pagina",
            parameters = {
                    @Parameter( name = "filtro", example = "01"),
                    @Parameter(name = "pagina", example = "0")
            }
    )
    @GetMapping("/obtener-formas-pago")
    public ResponseEntity<?> obtenerFormasPago(@RequestParam(required = false) String filtro,
                                               @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok().body(catalogoFormasPagoService.catalogoFormasPago(filtro, pagina).getContent());
    }

    /**
     * Muestra una lista de los detalles de un xml junto con los detalles de sus productos o servicios en caso de que existan
     *
     * @param idDetalleXML el ID del xml del cual se desea obtener sus detalles y productos
     * @param filtro       filtro por nombre de los productos o servicios
     * @return retorna el map de los detalles del xml junto con los detalles de sus productos
     */
    @Tag(name = "mostrar-productos-xml")
    @Operation(
            summary = "Devuelve la información de los productos del XML",
            description = "Recibe el filtro y pagina",
            parameters = {
                    @Parameter(name = "idDetalleXML", description = "id_dato_cfdi_xml", example = "0"),
                    @Parameter(name = "filtro", example = "")
            }
    )
    @GetMapping("/mostrar-productos-xml")
    public ResponseEntity<?> mostrarProductosXML(@RequestParam int idDetalleXML, @RequestParam(required = false) String filtro) {
        return ResponseEntity.ok().body(detallesXMLService.mostrarDetallesXML(idDetalleXML, filtro));
    }

    /**
     * Endpoint que consulta los datos de un xml guardado en la base de datos, para luego poder generar un archivo de Excel
     * el cual contiene todos los detalles de un xml. En caso de que sean generados más de un archivo, estos se comprimen en un zip
     *
     * @param periodo   ese el mes del cual se desea obtener los detalles, Este debe obtener en un formato de 2 dígitos
     * @param ejercicio ese el año del cual se desea obtener los detalles, Este debe obtener en un formato de 4 dígitos
     * @return retorna el archivo excel con los detalles de los xml
     */
    @Tag(name = "exportar-detalles-xml")
    @Operation(
            summary = "Devuelve el archivo de los datos de los XML",
            description = "Recibe el periodo y ejercicio",
            parameters = {
                    @Parameter(name = "periodo", description = "mes", example = "01"),
                    @Parameter(name = "ejercicio", description = "año", example = "2026")
            }
    )
    @GetMapping("/exportar-detalles-xml")
    public ResponseEntity<?> exportarDetallesXML(@RequestParam String periodo,
                                                 @RequestParam String ejercicio) {
        String filtro = ejercicio + "-" + periodo;
        List<Map<String, Object>> detalles = detallesXMLService.preprocesamientoCFDI(filtro);
        List<ByteArrayInputStream> archivosExcel = archivosDetallesXML.exportarDetallesXMLPorLotes(detalles);
        String nombreArchivo = detallesXMLService.armarNombreExcel(periodo, ejercicio);
        ByteArrayInputStream archivo;
        String extension;
        MediaType contentType;

        if (archivosExcel.size() > 1) {
            archivo = detallesXMLService.comprimirArchivosExcel(archivosExcel, nombreArchivo);
            extension = EXTENSION_ZIP;
            contentType = MediaType.parseMediaType("application/zip");
        } else {
            archivo = archivosExcel.get(0);
            extension = EXTENSION_XLSX;
            contentType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        }
        InputStreamResource resource = new InputStreamResource(archivo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombreArchivo + extension)
                .contentType(contentType)
                .body(resource);
    }

    /**
     * Endpoint que lee un CFDI en formato XML, lo lee, parsea y genera un archivo PDF, en donde con los datos del CFDI
     * genera un archivo de su representación con el formato de la Empresa
     *
     * @param idDatoCFDIXML el ID del xml del cual se desea obtener su representación, se obtiene un integer, se consulta el Archivo guardado
     *                     en el servidor para poder leerlo
     * @return retorna un archivo PDF con la representación del CFDI con el formato de Ficachi y un estatus 200 o un mensaje de error en caso de que algo llegue a fallar
     * @throws IOException tira una IOException en caso de que algo relacionado con la lectura del CFDI salga mal
     */
    @Tag(name = "consultar-representacion")
    @Operation(
            summary = "Devuelve el pdf con la información de la representación del XML",
            description = "Recibe el id_dato_cfdi_xml",
            parameters = {
                    @Parameter(name = "idDatoCFDIXML", description = "id_dato_cfdi_xml", example = "0"),
            }
    )
    @GetMapping("/consultar-representacion")
    public ResponseEntity<?> consultarRepresentacionCDFI(@RequestParam int idDatoCFDIXML) throws IOException {
        try {
            CFDI cfdi = archivosDetallesXML.obtenerDatosCDFDI(idDatoCFDIXML);
            byte[] pdfBytes = generarArchivoPDF.generarPDFRepresentacion(cfdi);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String fileName = cfdi.getComplemento().getTimbreFiscalDigital().getUuid() + ".pdf";
            headers.setContentDispositionFormData(HEADER_ATTACHMENT, fileName);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (DocumentException e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint que busca el CFDI guardado en la base de datos, descarga él .xml almacenado del servidor y la descarga para su uso
     *
     * @return Retorna un ResponseEntity con el archivo descargado o el mensaje de error en caso de que algo salga mal
     */
    @Tag(name = "descargar-xml")
    @GetMapping("/descargar-xml")
    public ResponseEntity<?> descargarXML(@RequestParam Integer idDetalleXML) {
        String rute = detallesXMLService.descargarXML(idDetalleXML);
        File archivoXML = new File(rute);
        logger.log(Level.INFO, "Ruta del archivo: {}", rute);
        if (!archivoXML.exists()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("4" + archivoXML);

        try {
            Path path = archivoXML.toPath();
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + archivoXML.getName())
                    .contentType(MediaType.parseMediaType("application/xml"))
                    .contentLength(archivoXML.length()).body(resource);
        } catch (IOException e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

     /**
     * Metodo para cambiar entre estatus en redis
        * 0=Cancelado
        * 1=Vigente
        * 2=Descartado
        * 3=Verificado
        * 4=Descartado y Cancelado
     * @return CODIGOS DE ESTATUS
     */
     @Tag(name = "cambiar-estatus-xml")
     @Operation(
             summary = "Devuelve el archivo de los datos de los XML",
             description = "Recibe el periodo y ejercicio",
             requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                     required = true,
                     description = "JSON con estos campos:" +
                                    "\\n- idXMLCambiarEstatus - id_dato_cfdi_xml " +
                                    "\\n- estatus ",
                     content = @Content(
                             mediaType = "application/json",
                             schema = @Schema(
                                     type = "string",
                                     example = "{\"idXMLCambiarEstatus\":\"0\",\"estatus\":3}"
                             )
                     )
             )
     )
     @PostMapping("/cambiar-estatus-xml")
     public ResponseEntity<?> cambiarEstatusXML(@RequestBody Map<String, Object> json,
                                                HttpServletRequest request) {

         try {
             Long id = json.get("idXMLCambiarEstatus") == null ? null : Long.valueOf(json.get("idXMLCambiarEstatus").toString());
             Integer estatus = Integer.parseInt(json.get("estatus").toString());
             String periodo = json.get("periodo") != null ? json.get("periodo").toString() : null;
             String ejercicio = json.get("ejercicio") != null ? json.get("ejercicio").toString() : null;
             if (estatus >4 || estatus < 0) {
                 return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                         KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, "El estatus debe de ser 0, 1, 2, 3 o 4"));
             }

             String accion = "";
             switch (estatus) {
                 case 0 -> accion = CADENA_CANCELAR;
                 case 1 -> accion = CADENA_VIGENTE;
                 case 2 -> accion = CADENA_DESCARTAR;
                 case 3 -> accion = CADENA_VERIFICAR;
                 case 4 -> accion = CADENA_DESCARTARYCANCELAR;
                 default -> accion = "";
             }
             boolean permisoAcceso = consultaDePermisos.permisoAccesoConsultaAlmacenDigital(CADENA_ALMACENDIGITAL, CADENA_IDENTIFICACIONXML, accion);
             if(!permisoAcceso){
                 Map<String, Object> body = new HashMap<>();
                 body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
                 body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
                 return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
             }
             return peticionHTTP.ejecutarPeticionHttp(() ->
                     detallesXMLService.cambiarStatusXML(id, estatus, periodo, ejercicio, request)
             );
         } catch (Exception e) {
             logger.log(Level.SEVERE, "Error en cambio de estatus masivo.", e);
             return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  "Fallo al castear", KEY_ERROR, "No disponible"));
         }
     }

    /**
     * Metodo que sirve para verificar varias facturas
     * @param payload lista de ids de facturas
     * @return mapa de estados
     */
    @Tag(name = "verificar-masivo")
    @Operation(
            summary = "Verifica los XML y devuelve la respuesta a la verificación"
    )
    @PostMapping("/verificar-masivo")
    public ResponseEntity<Map<String, Object>> verificarFacturasMasivamente(
            @RequestBody VerificacionMasivaRequestDTO payload,
            HttpServletRequest request) {

        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsultaAlmacenDigital(CADENA_ALMACENDIGITAL, CADENA_IDENTIFICACIONXML, CADENA_VERIFICAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        return peticionHTTP.ejecutarPeticionHttp(() ->
                detallesXMLService.verificarFacturasMasivamente(payload, request)
        );
    }


    /**
     * Metodo que modifica el campo id_centro de costos de la DB
     * Recibe la lista de ids y el id del CC
     * @return mapas de estado
     */
    @Tag(name = "asignar-centro-costos")
    @Operation(
            summary = "Devuelve el resultado de asignar los centros de costos",
            description = "Explicación: " +
                            "esdato determina si el idDetalle es id_dato_cfdi_xml (true), " +
                            "asignarTodos define si todos los productos pertenecerán al centro seleccionado, " +
                            "si no tiene ninguno, toma idDetalle como id_detalle_xml en detalles_xml"
    )
    @PatchMapping("/asignar-centro-costos")
    public ResponseEntity<?> asignarCentroCostos(@RequestBody CentroCostoDTO asignacion) {

        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsultaAlmacenDigital(CADENA_ALMACENDIGITAL, CADENA_IDENTIFICACIONXML, CADENA_ASIGNARCENTRO_DE_COSTOS);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }



        return peticionHTTP.ejecutarPeticionHttp(() ->
                detallesXMLService.asignarCentroCostos(asignacion.getIdDetalle(), asignacion.getIdCentroCosto(),
                        asignacion.getAsignarTodos(), asignacion.getEsDato(), false)
        );
    }

    @Tag(name = "checar-centro-costos")
    @Operation(
            summary = "Valida si es posible relacionar el xml con el centro de costo",
            description = "id: id_detalle_xml " +
                    "",
            parameters = {
                    @Parameter(name = "idDetalleXML", description = "id_dato_cfdi_xml", example = "0"),
            }
    )
    @GetMapping("/checar-centro-costos")
    public ResponseEntity<?> checarCentroCostos(@RequestParam Long id, @RequestParam Boolean esFactura,@RequestParam Long idCentroCosto) {
        return peticionHTTP.ejecutarPeticionHttp(() -> detallesXMLService.verificarExistenciaCentroCostos(id, esFactura, idCentroCosto));
    }

    /**
     * Metodo que devuelve los detalles del producto y su encabezado de la factura, con pageable
     * @param idDatoXML id del producto a consultar
     * @param pagina pagina a checar
     * @param filtroProducto para permitir buscar productos especificos
     * @return Datos del producto
     */
    @Tag(name = "detalle-producto")
    @GetMapping("/detalle-producto")
    public ResponseEntity<?> obtenerDetalleProducto(
            @RequestParam("idDatoXML") Long idDatoXML,
            @RequestParam(name = "pagina", required = false) Integer pagina,
            @RequestParam("producto") String filtroProducto) {
        ResponseEntity<Map<String, Object>> respuestaDelHelper = peticionHTTP.ejecutarPeticionHttp(() ->
                detallesXMLService.getFacturaConProductoPaginado(idDatoXML, pagina, filtroProducto));
        if (respuestaDelHelper.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> body = respuestaDelHelper.getBody();
            if (body != null && body.containsKey(KEY_RESULTADO)) {
                return ResponseEntity.ok((Map<String, Object>) body.get(KEY_RESULTADO));
            } else {
                Map<String, Object> errorBody = Map.of(
                        KEY_ESTATUS, CODIGO_ERRORINESPERADO,
                        KEY_MENSAJE, MENSAJE_ERROR_RESPUESTAMALFORMADA
                );
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(errorBody);
            }
        } else {
            return respuestaDelHelper;
        }

    }

    /**
     * Metodo que devuelve los datos de la factura con pagina 0, para ingresar directamente en las facturas y despues
     *  checar sus producto con detalle-producto
     * @param idFactura el id de la factura a ver
     * @param derecha si se quiere ver la factura anterior
     * @param izquierda si se quiere ver la faactura siguiente
     * @return dats de la factura y producto principal
     */
    @Tag(name = "detalle-factura")
    @GetMapping("/detalle-factura")
    public ResponseEntity<?> obtenerDetalleFactura(
            @RequestParam Long idFactura,
            @RequestParam boolean derecha,
            @RequestParam boolean izquierda,
            @RequestParam(required = false, defaultValue = "false") boolean reembolso) {

        ResponseEntity<Map<String, Object>> respuestaDelHelper = peticionHTTP.ejecutarPeticionHttp(() ->
                detallesXMLService.getDetalleFacturaPaginado(idFactura, izquierda, derecha, reembolso));

        if (respuestaDelHelper.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> body = respuestaDelHelper.getBody();
            if (body != null && body.containsKey(KEY_RESULTADO)) {
                return ResponseEntity.ok(body.get(KEY_RESULTADO));
            } else {
                Map<String, Object> errorBody = Map.of(
                        KEY_ESTATUS, CODIGO_ERRORINESPERADO,
                        KEY_MENSAJE, MENSAJE_ERROR_RESPUESTAMALFORMADA
                );
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorBody);
            }
        } else {
            return respuestaDelHelper;
        }
    }

    @Tag(name = "detalle-facturaV2")
    @GetMapping("/detalle-facturaV2")
    public ResponseEntity<Object> obtenerDetalleFacturaV2(@RequestBody List<Long> idFacturas) {
        try{
            Map<String, Object> detalleFactura = detallesXMLService.getDetalleFacturaPaginadoV2(idFacturas);
            return ResponseEntity.ok(detalleFactura);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    KEY_ESTATUS, CODIGO_ERRORINESPERADO,
                    KEY_MENSAJE, e.getMessage()));
        }
    }

    /**
     * Metodo que devuelve indicadores generales para la lista de xml
     *  Por ejemplo si en ese periodo existen incidencias
     * @return Map de resultados
     */
    @Tag(name = "indicadores-lista")
    @GetMapping("/indicadores-lista")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas(@RequestParam(required = false) String periodo,
                                                                   @RequestParam(required = false) String ejercicio) {

        ResponseEntity<Map<String, Object>> resp = peticionHTTP.ejecutarPeticionHttp(() -> detallesXMLService.obtenerEstadisticas(periodo, ejercicio));
        if (resp.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> body = resp.getBody();
            if (body != null && body.containsKey(KEY_RESULTADO)) {
                return ResponseEntity.ok((Map<String, Object>) body.get(KEY_RESULTADO));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, MENSAJE_ERROR_RESPUESTAMALFORMADA));
            }
        }
        return resp;
    }

    /**
     * Method que guarda los estatus almacenados en redis en la base de datos, asi como los centros de costo y los guarda
     * @return Map de estatus
     */
    @Tag(name = "guardado-automatico")
    @PostMapping("/guardado-automatico")
    public ResponseEntity<?> guardadoAutomatico() {
        return peticionHTTP.ejecutarPeticionHttp(detallesXMLService::guardadoAutomatico);
    }

    /**
     * Method que guarda  el cache de redis, lo elimina y guarda los centros de costo en la DB
     * @return Map de estatus
     */
    @Tag(name = "finalizar-modulo")
    @PostMapping("/finalizar-modulo")
    public ResponseEntity<?> finalizarModulo() {
        return peticionHTTP.ejecutarPeticionHttp(detallesXMLService::finalizar);
    }

    /**
     * Borra lo almacenado en redis
     * @return Map de estatus
     */
    @Tag(name = "descartar-cambios")
    @GetMapping("/descartar-cambios")
    public ResponseEntity<?> descartar() {
        return peticionHTTP.ejecutarPeticionHttp(detallesXMLService::descartarCambios);
    }

}
