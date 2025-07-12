package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import com.itextpdf.text.DocumentException;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos.ArchivosDetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos.GenerarArchivoPDF;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.AlmacenDigitalService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.DetallesXMLService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoFormaPagoService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoUsosCFDIService;
import org.json.JSONObject;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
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
            JSONObject jsonFiltros = new JSONObject(filtros);
            Map<String, Object> resultado = almacenDigitalServ.validarFiltrosCFDIs(jsonFiltros);

            if(resultado.get(KEY_ESTATUS).equals(CODIGO_EXITO) && !resultado.containsKey(KEY_ERROR)){

                return ResponseEntity.ok().body(detallesXMLService.obtenerDetallesXML(filtros).getContent());
            }

            return ResponseEntity.badRequest().body(resultado);
        } catch (Exception e){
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

    @PostMapping("/guardar-detalles-xml")
    public ResponseEntity<?> asignarCentroDeCostos(@RequestBody List<Map<String, Object>> detallesXML) {

        int respuesta = detallesXMLService.mandarAMetodos(detallesXML);
        Map<String, Object> resultado = new HashMap<>();
        resultado.put(KEY_ESTATUS, respuesta);
        if(respuesta == 0){
            return ResponseEntity.ok().body(resultado);
        }
        return ResponseEntity.badRequest().body(resultado);
    }

    @GetMapping("/consultar-representacion")
    public ResponseEntity<?> consultarRepresentacionCDFI(@RequestParam int idDetalleXML) throws Exception {
        try {
            CFDI cfdi = archivosDetallesXML.obtenerDatosCDFDI(idDetalleXML);
            byte[] pdfBytes = generarArchivoPDF.generarPDF(cfdi);
            // **Paso 3: Configurar la respuesta HTTP**
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            // El nombre del archivo se puede basar en el UUID del CFDI [cite: 78]
            String fileName = cfdi.getComplemento().getTimbreFiscalDigital().getUuid() + ".pdf";
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        }catch (DocumentException e) {
            e.printStackTrace(); // Considera usar un logger para errores
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}