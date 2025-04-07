package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.CatalogoCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.JerarquiaCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.TipoRegimenServiceImpl;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class CFDIServiceImpl implements CFDIService{

    private final DatosCFDIXMLRepository datosCFDIXMLRepo;
    private final CatalogoCFDIRepository catalogoCFDIRepo;
    private final JerarquiaCFDIRepository jerarquiaCFDIRepo;
    private final ArchivoRepository archivoRepo;
    private final DetallesXMLRepository detallesXMLRepo;
    private final TipoRegimenServiceImpl tipoRegimenServ;

    Logger logger = Logger.getLogger(CFDIServiceImpl.class.getName());

    public CFDIServiceImpl(DatosCFDIXMLRepository datosCFDIXMLRepo, CatalogoCFDIRepository catalogoCFDIRepo,
                           JerarquiaCFDIRepository jerarquiaCFDIRepo, ArchivoRepository archivoRepo,
                           DetallesXMLRepository detallesXMLRepo, TipoRegimenServiceImpl tipoRegimenServ) {
        this.datosCFDIXMLRepo = datosCFDIXMLRepo;
        this.catalogoCFDIRepo = catalogoCFDIRepo;
        this.jerarquiaCFDIRepo = jerarquiaCFDIRepo;
        this.archivoRepo = archivoRepo;
        this.detallesXMLRepo = detallesXMLRepo;
        this.tipoRegimenServ = tipoRegimenServ;
    }

    /**
     * Se hacen validaciones especificas para un archivo XML que contenga un CFDI, donde en caso que sea valido se subiran
     *  sus datos en las tablas archivos -> catalogo_cfdi -> jerarquia_cfdi -> datos_cfdi_xml.
     * @param fileRead Archivo a comprobar y extraer su información.
     * @param fileSave Archivo que se sube al servidor.
     * @param name Nombre original del archivo.
     * @param id Identificador del usuario general que subio el archivo.
     * @return <li>null - Se subío correctamente.</li> <li>Otro mensaje - Indica el problema que hice que le archivo fuera
     *  invalido.</li>
     */
    @Override
    public String subirCFDI(InputStream fileRead, InputStream fileSave, String name, Long id) throws IOException {
        String resultado = null;
        XmlMapper mapeoDeXML = new XmlMapper();
        mapeoDeXML.registerModule(new JavaTimeModule());
        Set<String> tiposValidos = Set.of("I", "E", "P");
        String nameNegrita = "<strong>" + name + "</strong>";
        try {
            CFDI cfdi = mapeoDeXML.readValue(fileRead, CFDI.class);

            System.out.println();
            System.out.println(cfdi.toString());

            if(!cfdi.getVersion().equals("4.0")){
                resultado = nameNegrita + " : El CFDI no es versión 4.0.";
                return resultado;
            }

            if(!cfdi.getReceptor().getRfc().equals(TenantContext.getCurrentRfc())){
                resultado = nameNegrita + " : El RFC del receptor no coincide con la empresa actual.";
                return resultado;
            }

            if(datosCFDIXMLRepo.existPorUUID(cfdi.getComplemento().getTimbreFiscalDigital().getUuid()) != 0){
                resultado = nameNegrita + " : El CFDI ya existe en la BD.";
                return resultado;
            }

            if(!tiposValidos.contains(cfdi.getTipoDeComprobante())){
                resultado = nameNegrita + " : El tipo de comprobante del CFDI ingresado no es admitido.";
                return resultado;
            }

            String uuidOriginal = cfdi.getComplemento().getTimbreFiscalDigital().getUuid();

            guardarCatalogodeCFDI(uuidOriginal, false);
            cfdi.setIdArchivo(guardarArchivoCFDI(fileSave, uuidOriginal + EXTENSION_XML));
            cfdi.setIdUsuarioGeneral(id);
            guardarDatosCFDI(cfdi);
            guardarRelaciones(cfdi, uuidOriginal);
            return resultado;
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return nameNegrita + " : No es un archivo XML valido.";
        }
    }

    /**
     * Se verifica el tipo de comprobante para luego comprobar si cuenta con relaciones, donde en caso de ser así se
     *  suben a catalogo_cfdi para luego relacionarlo en jerarquia_cfdi.
     * @param cfdi Objeto que contiene toda la información extraida del CFDI.
     * @param uuidOriginal Identificador del archivo que se esta subiendo ahora mismo.
     */
    private void guardarRelaciones(CFDI cfdi, String uuidOriginal) {
        if(cfdi.getTipoDeComprobante().equals("P")){
            if(cfdi.getComplemento().getPagos() != null){
                cfdi.getComplemento().getPagos().getPago().getDoctoRelacionado().forEach(relacion -> {
                    String uuidRelacion = relacion.getIdDocumento();
                    guardarCatalogodeCFDI(uuidRelacion, true);
                    guardarJerarquiaCFDI(uuidOriginal, uuidRelacion, "P01");
                });
            }
        } else {
            if(cfdi.getCfdiRelacionados() != null){
                cfdi.getCfdiRelacionados().forEach(relacion -> {
                    String uuidRelacion = relacion.getRelacionado().getUuid();
                    guardarCatalogodeCFDI(uuidRelacion, true);
                    guardarJerarquiaCFDI(uuidOriginal, uuidRelacion, relacion.getTipoRelacion());
                });
            }
        }
    }

    /**
     * Se encarga de subir el archivo al servidor cambiandole el nombre para darle el formato correcto.
     * @param inputStream Archivo a subir al servidor.
     * @param name Nombre que se le va a asignar al documento ('UUID' + .xml).
     * @return Identificaodr de la tabla archivos que ahora tiene el archivo subido.
     */
    private Long guardarArchivoCFDI(InputStream inputStream, String name) throws IOException {
        String rutaCom = FilesPath.pathGenerator(TenantContext.getCurrentRfc(),
                "M01", "M01-AL", "M01-AL01", name);
        JSONObject body = FilesPath.saveFile(inputStream, rutaCom, false);
        Archivo nuevo = new Archivo();

        nuevo.setNombre(body.getString(KEY_NOMBREARCHIVO));
        nuevo.setRuta(body.getString(ARCHIVO_RUTA));
        archivoRepo.save(nuevo);
        return nuevo.getIdArchivo();
    }

    /**
     * Se encarga de extraer todos los datos necesarios del CFDI para subirlo a la tabla datos_cfdi_xml.
     * @param cfdi Objeto que extrajo toda la información del CFDI.
     */
    private void guardarDatosCFDI(CFDI cfdi) {
        DatosCFDIXML nuevo = new DatosCFDIXML();

        String uuidActual = cfdi.getComplemento().getTimbreFiscalDigital().getUuid();
        nuevo.setIdCatalogoCfdi(uuidActual);
        nuevo.setIdMoneda(cfdi.getMoneda());
        nuevo.setIdFormaPago(cfdi.getFormaPago());
        nuevo.setIdArchivo(cfdi.getIdArchivo());
        nuevo.setIdUsuarioGeneral(cfdi.getIdUsuarioGeneral());
        nuevo.setFechaTimbrado(cfdi.getComplemento().getTimbreFiscalDigital().getFechaTimbrado());
        nuevo.setFechaAlta(LocalDateTime.now().minusHours(6));
        nuevo.setRfcEmisor(cfdi.getEmisor().getRfc());
        if(tipoRegimenServ.obtenerPorFisica(cfdi.getEmisor().getRegimen(), 0).isEmpty()){
            nuevo.setRazonSocial(cfdi.getEmisor().getNombre());
        } else {
            nuevo.setNombreCompleto(cfdi.getEmisor().getNombre());
        }
        nuevo.setRfcReceptor(cfdi.getReceptor().getRfc());
        nuevo.setTotal(cfdi.getTotal());
        nuevo.setEstatusSat(jerarquiaCFDIRepo.validarRelacionPorUUID(uuidActual));
        nuevo.setEstatus(nuevo.getEstatusSat());
        nuevo.setSerie(cfdi.getSerie());
        nuevo.setFolio(cfdi.getFolio());
        nuevo.setTipoComprobante(cfdi.getTipoDeComprobante());
        nuevo.setMetodoPago(cfdi.getMetodoPago());
        nuevo.setSubtotal(cfdi.getSubTotal());
        Impuestos imps = cfdi.getImpuestos();

        if(imps != null){
            BigDecimal retTot = imps.getTotalImpuestosRetenidos();
            BigDecimal trasTot = imps.getTotalImpuestosTrasladados();
            Retencion reten = imps.getRetencion();
            Traslado trasl = imps.getTrasladado();

            if(reten != null){
                nuevo.setImpuestoRetenidoIsr(reten.getIsr());
                nuevo.setImpuestosRetenidoIva(reten.getIva());
                nuevo.setImpuestoRetenidoIeps(reten.getIeps());
            }
            if(trasl != null){
                nuevo.setImpuestosTrasladadoIva(trasl.getIva());
                nuevo.setImpuestoTrasladadoIeps(trasl.getIeps());
            }
        }
        ImpuestosLocales impsLoc = cfdi.getComplemento().getImpuestosLocales();

        if(impsLoc != null){
            BigDecimal retLoc = impsLoc.getTotaldeRetenciones();
            BigDecimal trasLoc = impsLoc.getTotaldeTraslados();

            if(retLoc != null){
                nuevo.setImpuestosRetenidoLocal(retLoc);
            }
            if(trasLoc != null){
                nuevo.setImpuestosTrasladadoLocal(trasLoc);
            }
        }

        if(cfdi.getDescuento() != null) {
            nuevo.setDescuento(cfdi.getDescuento());
        }
        datosCFDIXMLRepo.save(nuevo);
        guardarDetallesXML(cfdi, nuevo.getIdDatoCfdiXml());
    }

    /**
     * Se encarga de extraer todos los datos necesarios del CFDI para subirlo a la tabla detalles_xml.
     * @param cfdi Objeto que extrajo toda la información del CFDI.
     * @param id Identificador del objeto DatosCFDIXML.
     */
    private void guardarDetallesXML(CFDI cfdi, Long id) {
        cfdi.getConcepto().getValores().forEach(ccpt -> {
            DetallesXML nuevo = new DetallesXML();

            nuevo.setIdDatoCfdiXml(id);
            nuevo.setProducto(ccpt.getDescripcion());
            nuevo.setIdUnidadMedida(ccpt.getClaveUnidad());
            nuevo.setIdClaveProductoServicio(ccpt.getClaveProdServ());
            nuevo.setCantidad(ccpt.getCantidad());
            nuevo.setPrecioUnitario(ccpt.getValorUnitario());
            nuevo.setSubtotal(ccpt.getSubTotal());
            if(ccpt.getDescuento() != null){
                nuevo.setDescuento(ccpt.getDescuento());
            }
            Impuestos imps = ccpt.getImpuestos();

            if(imps != null){
                Retencion reten = imps.getRetencion();
                Traslado trasl = imps.getTrasladado();

                if(trasl != null){
                    nuevo.setImpuestoTrasladadoIva(trasl.getIva());
                    nuevo.setImpuestoTrasladadoIeps(trasl.getIeps());
                }
                if(reten != null){
                    nuevo.setImpuestoTrasladadoIva(reten.getIva());
                    nuevo.setImpuestoRetenidoIsr(reten.getIsr());
                    nuevo.setImpuestoTrasladadoIeps(reten.getIeps());
                }
            }
            nuevo.setTotal(ccpt.getTotal());
            detallesXMLRepo.save(nuevo);
        });

    }

    /**
     * Se encarga de subir un nuevo valor para la tabla catalogo_cfdi a partir de los pocos datos que se pueden extraer
     *  de las relaciones en un CFDI, siendo que para asignarle el estatus se toma en cuenta primero si el nuevo valor
     *  que se subira a la tabla proviene de una relación, en caso que sea así entonces se comprueba su existencia para
     *  decidir el estatus que se le asignara, pero si no lo es entonces simplemente se le asigna un 1 indicando que
     *  sus datos se encuentran en datos_cfdi_xml.
     * @param uuid Identificador del CFDI.
     * @param relacionado Valor que indica si el CFDI se obtuvo por relación o del propio CFDI que se esta subiendo.
     */
    private void guardarCatalogodeCFDI(String uuid, boolean relacionado) {
        CatalogoCFDI nuevo = new CatalogoCFDI();

        nuevo.setEstatus(relacionado ? catalogoCFDIRepo.getEstatusPorExistencia(uuid) : 1);
        nuevo.setIdCatalogoCfdi(uuid);
        catalogoCFDIRepo.save(nuevo);
    }

    /**
     * Se encarga de guardar la relación entre 2 CFDIs con ayuda de sus identifacadores y el tipo de la relación que
     *  tienen.
     * @param uuidOr Identificador del CFDI que se esta leyendo actualmente.
     * @param uuidRel Identificador del CFDI que esta relacionado al CFDI antes mencionado.
     * @param tipo identificador del tipo de relación que tienen los CFDIs.
     */
    private void guardarJerarquiaCFDI(String uuidOr, String uuidRel, String tipo){
        JerarquiaCFDI nuevo = new JerarquiaCFDI();

        nuevo.setIdCatalogoCfdiSuperior(uuidRel);
        nuevo.setIdCatalogoCfdi(uuidOr);
        nuevo.setIdTipoRelacionCfdi(tipo);
        if(tipo.equals("04") && datosCFDIXMLRepo.existPorUUID(uuidRel) > 0){
            datosCFDIXMLRepo.actualizarEstatusSistemaANDSAT(uuidRel, 0);
        }
        jerarquiaCFDIRepo.save(nuevo);
    }

}