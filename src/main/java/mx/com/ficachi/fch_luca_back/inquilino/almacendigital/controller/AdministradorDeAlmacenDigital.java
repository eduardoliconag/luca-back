package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos.ArchivosDetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.AlmacenDigitalService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.DetallesXMLService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CatalogoFormaPago;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoUsoCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoFormaPagoService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CatalogoUsosCFDIService;
import org.json.JSONObject;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static org.bouncycastle.asn1.cms.CMSAttributes.contentType;

@RestController
@RequestMapping( "/fch-luca/almacen-digital" )
public class AdministradorDeAlmacenDigital {

    private final AlmacenDigitalService almacenDigitalServ;
    private final DetallesXMLService detallesXMLService;
    private final CatalogoUsosCFDIService catalogoUsosCFDIService;
    private final CatalogoFormaPagoService catalogoFormasPagoService;
    private final ArchivosDetallesXML archivosDetallesXML;

    Logger logger = Logger.getLogger(AdministradorDeAlmacenDigital.class.getName());

    public AdministradorDeAlmacenDigital(AlmacenDigitalService almacenDigitalServ, DetallesXMLService detallesXMLService,
                                         CatalogoUsosCFDIService catalogoUsosCFDIService, CatalogoFormaPagoService catalogoFormasPagoService,
                                         ArchivosDetallesXML archivosDetallesXML) {
        this.almacenDigitalServ = almacenDigitalServ;
        this.detallesXMLService = detallesXMLService;
        this.catalogoUsosCFDIService = catalogoUsosCFDIService;
        this.catalogoFormasPagoService = catalogoFormasPagoService;
        this.archivosDetallesXML = archivosDetallesXML;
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
        ByteArrayOutputStream archivo = archivosDetallesXML.GenerarDocumento(idDetalleXML);
        byte[] contenido = archivo.toByteArray();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + "test.docx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(contenido);
    }
}