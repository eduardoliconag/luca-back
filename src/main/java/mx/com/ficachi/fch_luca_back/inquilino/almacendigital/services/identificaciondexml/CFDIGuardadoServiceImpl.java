package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.CatalogoCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.JerarquiaCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.TipoRegimenServiceImpl;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.DateServer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class CFDIGuardadoServiceImpl implements CFDIGuardadoService {

    private final SessionService sessionServ;
    private final CatalogoCFDIRepository catalogoCFDIRepo;
    private final JerarquiaCFDIRepository jerarquiaCFDIRepo;
    private final ArchivoRepository archivoRepo;
    private final DetallesXMLRepository detallesXMLRepo;
    private final TipoRegimenServiceImpl tipoRegimenServ;
    private final DatosCFDIXMLRepository datosCFDIXMLRepo;
    private final DateServer dateServer;

    public CFDIGuardadoServiceImpl(SessionService sessionServ, CatalogoCFDIRepository catalogoCFDIRepo,
                                   JerarquiaCFDIRepository jerarquiaCFDIRepo, ArchivoRepository archivoRepo,
                                   DetallesXMLRepository detallesXMLRepo, TipoRegimenServiceImpl tipoRegimenServ,
                                   DatosCFDIXMLRepository datosCFDIXMLRepo, DateServer dateServer) {
        this.sessionServ = sessionServ;
        this.catalogoCFDIRepo = catalogoCFDIRepo;
        this.jerarquiaCFDIRepo = jerarquiaCFDIRepo;
        this.archivoRepo = archivoRepo;
        this.detallesXMLRepo = detallesXMLRepo;
        this.tipoRegimenServ = tipoRegimenServ;
        this.datosCFDIXMLRepo = datosCFDIXMLRepo;
        this.dateServer = dateServer;

    }

    /**
     * Se encarga de hacer por completo lo que respecta a la subida de los CFDIs y su información a la BD pero con la
     *  adición de la implementación del rollback donde si hay un error se cancela en su totalidad la subida.
     * @param archivosProcesados Listado de archivos que se subirán a la BD.
     * @param archivosValidos Registro de archivos que son válidos.
     * @param botId Identificador del bot.
     * @param idUsuario Identificador del usuario del solicitante.
     * @param totalAux Cantidad total de archivos recibidos usado en caso de que ningún archivo sea valido.
     */
  //  @Transactional(rollbackFor = Exception.class)   -> SE LE QUITO EL ROLLBACK
    public void guardarCFDIsProcesados(List<CFDIProcesado> archivosProcesados, List<String> archivosValidos,
                                                  String botId, Long idUsuario, int totalAux, List<String> archivosInvalidos, boolean esSubida) {


        if (Thread.currentThread().isInterrupted()) {
            return;
        }

        if(archivosProcesados.isEmpty()) sessionServ.registerSubidaBot(100, totalAux, totalAux, botId);
        int total = archivosProcesados.size();

        for (CFDIProcesado procesado : archivosProcesados) {

            if (Thread.currentThread().isInterrupted()) {
                return;
            }

            String uuidOriginal = procesado.getUuid();
            try {
                CFDI cfdi = procesado.getCfdi();
                guardarCatalogodeCFDI(uuidOriginal, false);
                cfdi.setIdArchivo(guardarArchivoCFDIEnBD(procesado.getRutaArchivo(), uuidOriginal + EXTENSION_XML));
                cfdi.setIdUsuarioGeneral(idUsuario);
                guardarDatosCFDI(cfdi, procesado.getAdvertencias());
                guardarRelaciones(cfdi, uuidOriginal);
                if (procesado.getMensajeError() != null && !procesado.getMensajeError().isEmpty()) {

                    if (esSubida){
                        archivosInvalidos.addAll(procesado.getMensajeError()); //todo agregar campo de si es subida
                    }
                } else {
                    archivosValidos.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO,
                            procesado.getNombreOriginal()) + MENSAJE_EXITO_CONCATENADO_CFDI_SUBIDA);
                }


            } catch (Exception e) {
                // Solo si NO fue cancelación
                if (!Thread.currentThread().isInterrupted()) {
                    sessionServ.registerSubidaBot(-1, 0, 0, botId);
                }

                throw new IllegalArgumentException(
                        String.format(LOGGER_ERROR_SUBIDACFDI, uuidOriginal, e.getMessage())
                );
            }
            finally {
                if (!Thread.currentThread().isInterrupted()) {
                    sessionServ.registerSubidaBot(99, total, totalAux, botId);
                }
            }
        }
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
     * Encargado de subir el registro del archivo CFDI a la BD.
     * @param rutaArchivo Ubicación del archivo en el servidor.
     * @param nombreArchivo Nombre del archivo.
     * @return Identificador del archivo en la BD.
     */
    private Long guardarArchivoCFDIEnBD(String rutaArchivo, String nombreArchivo) {
        try {
            Archivo nuevo = new Archivo(rutaArchivo, nombreArchivo);
            archivoRepo.save(nuevo);
            return nuevo.getIdArchivo();

        }catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(String.format(MENSAJE_ERROR_SUBIDACFDI,
                    nombreArchivo,  e.getMessage()));
        }
    }

    /**
     * Se encarga de extraer todos los datos necesarios del CFDI para subirlo a la tabla datos_cfdi_xml.
     * @param cfdi Objeto que extrajo toda la información del CFDI.
     */
    private void guardarDatosCFDI(CFDI cfdi, int incidencias) {

        DatosCFDIXML nuevo = new DatosCFDIXML();
        String uuidActual = cfdi.getComplemento().getTimbreFiscalDigital().getUuid();
        String moneda = cfdi.getMoneda();
        BigDecimal tipoCambio = cfdi.getTipoCambio() != null ? cfdi.getTipoCambio() : BigDecimal.ZERO;
        Integer lugarExpedicion = cfdi.getLugarExpedicion() ;
        String regimenFiscal = cfdi.getEmisor().getRegimen();
        Integer idRegimenFiscal = tipoRegimenServ.obtenerIdTipoRegimen(regimenFiscal);
        nuevo.setIdCatalogoCfdi(uuidActual);
        nuevo.setIdMoneda(moneda);
        nuevo.setLugarExpedicion(lugarExpedicion);
        nuevo.setTipoCambio(tipoCambio);
        nuevo.setIdTipoRegimen(idRegimenFiscal);
        nuevo.setMetodoPago(cfdi.getMetodoPago());
        nuevo.setIdFormaPago(cfdi.getFormaPago());
        nuevo.setIdArchivo(cfdi.getIdArchivo());
        nuevo.setIdCatalogoUsoCFDI(cfdi.getReceptor().getUsoCFDI());
        nuevo.setIdUsuarioGeneral(cfdi.getIdUsuarioGeneral());
        nuevo.setFechaEmision(cfdi.getFecha());
        nuevo.setFechaTimbrado(cfdi.getComplemento().getTimbreFiscalDigital().getFechaTimbrado());
        nuevo.setAdvertencia(incidencias);
        nuevo.setFechaAlta(dateServer.getNTPDateTimestamp());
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

            if(retLoc != null) nuevo.setImpuestosRetenidoLocal(retLoc);
            if(trasLoc != null) nuevo.setImpuestosTrasladadoLocal(trasLoc);
        }

        if(cfdi.getDescuento() != null) nuevo.setDescuento(cfdi.getDescuento());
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
            Impuestos imps = ccpt.getImpuestos();

            if(ccpt.getDescuento() != null)nuevo.setDescuento(ccpt.getDescuento());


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
     * Se verifica el tipo de comprobante para luego comprobar si cuenta con relaciones, donde en caso de ser así se
     *  suben a catalogo_cfdi para luego relacionarlo en jerarquia_cfdi.
     * @param cfdi Objeto que contiene toda la información extraida del CFDI.
     * @param uuidOriginal Identificador del archivo que se esta subiendo ahora mismo.
     */
    private void guardarRelaciones(CFDI cfdi, String uuidOriginal) {
        if(cfdi.getTipoDeComprobante().equals("P")){
            if(cfdi.getComplemento().getPagos() != null){
                List<Pago> pagos = cfdi.getComplemento().getPagos().getPago();
                for(Pago pago : pagos){
                    for(DoctoRelacionado doctoRel : pago.getDoctoRelacionado()){
                        String uuidRelacion = doctoRel.getIdDocumento();
                        guardarCatalogodeCFDI(uuidRelacion, true);
                        guardarJerarquiaCFDI(uuidOriginal, uuidRelacion, "P01");
                    }
                }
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