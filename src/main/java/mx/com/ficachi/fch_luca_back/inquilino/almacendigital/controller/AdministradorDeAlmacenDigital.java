package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import com.itextpdf.text.DocumentException;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos.ArchivosDetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos.GenerarArchivoPDF;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.AlmacenDigitalService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.DetallesXMLService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoFormaPagoService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoUsosCFDIService;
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
@RequestMapping( "/fch-luca/almacen-digital" )
public class AdministradorDeAlmacenDigital {

    private final AlmacenDigitalService almacenDigitalServ;
    private final DetallesXMLService detallesXMLService;
    private final CatalogoUsosCFDIService catalogoUsosCFDIService;
    private final CatalogoFormaPagoService catalogoFormasPagoService;
    private final ArchivosDetallesXML archivosDetallesXML;
    private final GenerarArchivoPDF generarArchivoPDF;

    Logger logger = Logger.getLogger(AdministradorDeAlmacenDigital.class.getName());

    public AdministradorDeAlmacenDigital(AlmacenDigitalService almacenDigitalServ, DetallesXMLService detallesXMLService,
                                         CatalogoUsosCFDIService catalogoUsosCFDIService, CatalogoFormaPagoService catalogoFormasPagoService,
                                         ArchivosDetallesXML archivosDetallesXML, GenerarArchivoPDF generarArchivoPDF) {
        this.almacenDigitalServ = almacenDigitalServ;
        this.detallesXMLService = detallesXMLService;
        this.catalogoUsosCFDIService = catalogoUsosCFDIService;
        this.catalogoFormasPagoService = catalogoFormasPagoService;
        this.archivosDetallesXML = archivosDetallesXML;
        this.generarArchivoPDF = generarArchivoPDF;
    }

    @PutMapping("/obtener-lista-xml")
    public ResponseEntity<?> obtenerXmls(@RequestBody String filtros) {

        try {
            return ResponseEntity.ok().body(detallesXMLService.obtenerDetallesXML(filtros).getContent());
        } catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_ERROR,
                    e.getMessage(), KEY_RESULTADO, Collections.emptyList()));
        }
    }

    @GetMapping("/obtener-datos-xml")
    public ResponseEntity<?> obtenerDatosXml(@RequestParam int idDetalleXML) {
        try {
            return ResponseEntity.ok().body(detallesXMLService.obtenerDatosXML(idDetalleXML));
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_ERROR,
                    e.getMessage(), KEY_RESULTADO, Collections.emptyList()));
        }
    }

    @GetMapping("/filtro-usos-cfdi")
    public ResponseEntity<?> obtenerFiltrosUsosCFDI(@RequestParam(required = false) String filtro,
                                                    @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok().body(catalogoUsosCFDIService.catalogoUsosCFDI(filtro, pagina).getContent());
    }

    @GetMapping("/obtener-formas-pago")
    public ResponseEntity<?> obtenerFormasPago(@RequestParam(required = false) String filtro,
                                               @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok().body(catalogoFormasPagoService.catalogoFormasPago(filtro, pagina).getContent());
    }

    @GetMapping("/mostrar-productos-xml")
    public ResponseEntity<?> mostrarProductosXML(@RequestParam int idDetalleXML, @RequestParam(required = false) String filtro) {

        return ResponseEntity.ok().body(detallesXMLService.mostrarDetallesXML(idDetalleXML, filtro));

    }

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
            extension = ".zip";
            contentType = MediaType.APPLICATION_OCTET_STREAM;
        } else {
            archivo = archivosExcel.get(0);
            extension = ".xlsx";
            contentType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        }

        InputStreamResource resource = new InputStreamResource(archivo);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombreArchivo + extension)
                .contentType(contentType)
                .body(resource);
    }

    @PostMapping("/guardar-datos-detalles-xml")
    public ResponseEntity<?> asignarVerificacionMultiple(@RequestBody Map<String, Object> detallesXML) {

        Map<String, String> respuesta = detallesXMLService.mandarAMetodos(detallesXML);

        if(respuesta.get(KEY_MENSAJE) == null) {
            return ResponseEntity.ok().body(respuesta);
        }
        return ResponseEntity.badRequest().body(respuesta);
    }

    @GetMapping("/consultar-representacion")
    public ResponseEntity<?> consultarRepresentacionCDFI(@RequestParam int idDetalleXML) throws Exception {
        try {
            CFDI cfdi = archivosDetallesXML.obtenerDatosCDFDI(idDetalleXML);
            byte[] pdfBytes = generarArchivoPDF.generarPDFRepresentacion(cfdi);
            // **Paso 3: Configurar la respuesta HTTP**
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            // El nombre del archivo se puede basar en el UUID del CFDI [cite: 78]
            String fileName = cfdi.getComplemento().getTimbreFiscalDigital().getUuid() + ".pdf";
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        }catch (DocumentException e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Descarga el 11 excel de la plantilla
     * @return descarga la plantilla para cargar empresas vacia
     */
    @GetMapping("/descargar-xml")
    public ResponseEntity<?> descargarXML(@RequestParam Integer idDetalleXML){


        String rute = detallesXMLService.descargarXML(idDetalleXML);
        File ArchivoXML = new File(rute);

        // Depuración: Verificar la ruta del archivo
        System.out.println("Ruta del archivo: " + rute);

        if (!ArchivoXML.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("4"+ ArchivoXML);
        }

        try {
            Path path = ArchivoXML.toPath();
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + ArchivoXML.getName())
                    .contentType(MediaType.parseMediaType("application/xml"))
                    .contentLength(ArchivoXML.length())
                    .body(resource);
        } catch (IOException e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}