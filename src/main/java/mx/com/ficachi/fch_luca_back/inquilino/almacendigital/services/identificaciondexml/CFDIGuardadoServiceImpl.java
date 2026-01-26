package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.Complemento;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.DoctoRelacionado;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.Pago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.Totales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdelpago.ImpuestosP;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdelpago.RetencionP;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdelpago.TrasladoP;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.Impuestos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.ImpuestosLocales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.Retencion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.Traslado;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.CatalogoCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.JerarquiaCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago.DatosPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.TipoRegimenServiceImpl;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.DateServer;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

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
    private final DatosPagoRepository datosPagoRepository;
    private final DateServer dateServer;

    public CFDIGuardadoServiceImpl(SessionService sessionServ, CatalogoCFDIRepository catalogoCFDIRepo,
                                   JerarquiaCFDIRepository jerarquiaCFDIRepo, ArchivoRepository archivoRepo,
                                   DetallesXMLRepository detallesXMLRepo, TipoRegimenServiceImpl tipoRegimenServ,
                                   DatosCFDIXMLRepository datosCFDIXMLRepo, DateServer dateServer,
                                   DatosPagoRepository datosPagoRepository) {
        this.sessionServ = sessionServ;
        this.catalogoCFDIRepo = catalogoCFDIRepo;
        this.jerarquiaCFDIRepo = jerarquiaCFDIRepo;
        this.archivoRepo = archivoRepo;
        this.detallesXMLRepo = detallesXMLRepo;
        this.tipoRegimenServ = tipoRegimenServ;
        this.datosCFDIXMLRepo = datosCFDIXMLRepo;
        this.dateServer = dateServer;
        this.datosPagoRepository = datosPagoRepository;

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
                guardarRelaciones(cfdi, uuidOriginal);
                guardarDatosCFDI(cfdi, procesado.getAdvertencias());
                if (procesado.getMensajeError() != null && !procesado.getMensajeError().isEmpty()) {

                    if (esSubida){
                        archivosInvalidos.addAll(procesado.getMensajeError()); //todo agregar campo de si es subida
                    }
                } else {
                    archivosValidos.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO,
                            procesado.getNombreOriginal()) + MENSAJE_EXITO_CONCATENADO_CFDI_SUBIDA);
                }


            } catch (Exception e) {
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
        nuevo.setIdCatalogoCfdi(uuidActual);
        nuevo.setIdMoneda(moneda);
        nuevo.setLugarExpedicion(cfdi.getLugarExpedicion());
        nuevo.setTipoCambio(tipoCambio);

        // Regimen y Usuario
        String regimenFiscal = cfdi.getEmisor().getRegimen();
        Integer idRegimenFiscal = tipoRegimenServ.obtenerIdTipoRegimen(regimenFiscal);
        nuevo.setIdTipoRegimen(idRegimenFiscal);
        nuevo.setIdUsuarioGeneral(cfdi.getIdUsuarioGeneral());
        nuevo.setIdArchivo(cfdi.getIdArchivo());

        // Datos Fiscales Generales
        nuevo.setMetodoPago(cfdi.getMetodoPago());
        nuevo.setIdFormaPago(cfdi.getFormaPago());
        nuevo.setIdCatalogoUsoCFDI(cfdi.getReceptor().getUsoCFDI());

        // --- FECHAS ---
        // Fecha Emisión: Cuándo se generó el XML
        nuevo.setFechaEmision(cfdi.getFecha());
        // Fecha Timbrado: Cuándo lo certificó
        nuevo.setFechaTimbrado(cfdi.getComplemento().getTimbreFiscalDigital().getFechaTimbrado());
        // Fecha Alta: Cuándo se sube al sistema
        nuevo.setFechaAlta(dateServer.getNTPDateTimestamp());

        nuevo.setAdvertencia(incidencias);
        nuevo.setRfcEmisor(cfdi.getEmisor().getRfc());

        // Lógica de Nombre/Razón Social
        if(tipoRegimenServ.obtenerPorFisica(cfdi.getEmisor().getRegimen(), 0).isEmpty()){
            nuevo.setRazonSocial(cfdi.getEmisor().getNombre());
        } else {
            nuevo.setNombreCompleto(cfdi.getEmisor().getNombre());
        }

        nuevo.setRfcReceptor(cfdi.getReceptor().getRfc());

        nuevo.setTotal(cfdi.getTotal()); // En P será 0
        nuevo.setSubtotal(cfdi.getSubTotal()); // En P será 0

        nuevo.setEstatusSat(jerarquiaCFDIRepo.validarRelacionPorUUID(uuidActual));
        nuevo.setEstatus(nuevo.getEstatusSat());
        nuevo.setSerie(cfdi.getSerie());
        nuevo.setFolio(cfdi.getFolio());
        nuevo.setTipoComprobante(cfdi.getTipoDeComprobante());

        // Impuestos Globales (Nodo Raíz)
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

        // Impuestos Locales (Complemento)
        ImpuestosLocales impsLoc = cfdi.getComplemento().getImpuestosLocales();
        if(impsLoc != null){
            BigDecimal retLoc = impsLoc.getTotaldeRetenciones();
            BigDecimal trasLoc = impsLoc.getTotaldeTraslados();

            if(retLoc != null) nuevo.setImpuestosRetenidoLocal(retLoc);
            if(trasLoc != null) nuevo.setImpuestosTrasladadoLocal(trasLoc);
        }
        if(cfdi.getDescuento() != null) nuevo.setDescuento(cfdi.getDescuento());

        // Guardamos la entidad principal
        datosCFDIXMLRepo.save(nuevo);
        // Guardamos la cabecera de Pagos
        if ("P".equals(cfdi.getTipoDeComprobante())) {
            guardarDetallesPagos(cfdi, nuevo.getIdDatoCfdiXml());
        }
        // Llamamos a los detalles
        guardarDetallesXML(cfdi, nuevo.getIdDatoCfdiXml());
    }

    /**
     * Se encarga de extraer todos los datos necesarios del CFDI para subirlo a la tabla detalles_xml.
     * @param cfdi Objeto que extrajo toda la información del CFDI.
     * @param id Identificador del objeto DatosCFDIXML.
     */
    private void guardarDetallesXML(CFDI cfdi, Long id) {



        if ("P".equals(cfdi.getTipoDeComprobante())) {
            if (cfdi.getComplemento() != null && cfdi.getComplemento().getPagos() != null) {
                List<Pago> listaPagos = cfdi.getComplemento().getPagos().getPago();

                if (listaPagos != null) {
                    for (Pago pago : listaPagos) {
                        if (pago.getDoctoRelacionado() != null && !pago.getDoctoRelacionado().isEmpty()) {
                            for (DoctoRelacionado docRel : pago.getDoctoRelacionado()) {

                                DetallesXML nuevo = new DetallesXML();
                                nuevo.setIdDatoCfdiXml(id);

                                Long idJerarquia = guardarJerarquiaInterna(cfdi.getComplemento().getTimbreFiscalDigital().getUuid(), docRel.getIdDocumento(), "P01");
                                nuevo.setIdJerarquia(idJerarquia);

                                // 2. DATOS DEL DETALLE
                                nuevo.setProducto("Pago a Factura: " + docRel.getIdDocumento());
                                nuevo.setIdClaveProductoServicio("84111506");
                                nuevo.setIdUnidadMedida("ACT");
                                nuevo.setCantidad(BigDecimal.ONE);

                                // 3. MONTOS INDIVIDUALES
                                BigDecimal importePagado = docRel.getPago();
                                nuevo.setPrecioUnitario(importePagado);
                                nuevo.setSubtotal(importePagado);
                                nuevo.setTotal(importePagado);


                                detallesXMLRepo.save(nuevo);
                            }
                        } else {
                            // CASO BORDE: Es un Anticipo o Pago sin relación directa
                            // Guardamos el pago general si no hay desglose
                            guardarDetallePagoGeneral(pago, id);
                        }
                    }
                }
            }
        }

        else {
            if (cfdi.getConcepto() != null && cfdi.getConcepto().getValores() != null) {
                cfdi.getConcepto().getValores().forEach(ccpt -> {
                    DetallesXML nuevo = new DetallesXML();

                    nuevo.setIdDatoCfdiXml(id);
                    nuevo.setIdJerarquia(null);
                    nuevo.setProducto(ccpt.getDescripcion());
                    nuevo.setIdUnidadMedida(ccpt.getClaveUnidad());
                    nuevo.setIdClaveProductoServicio(ccpt.getClaveProdServ());
                    nuevo.setCantidad(ccpt.getCantidad());
                    nuevo.setPrecioUnitario(ccpt.getValorUnitario());
                    nuevo.setSubtotal(ccpt.getSubTotal());
                    nuevo.setTotal(ccpt.getTotal());

                    if (ccpt.getDescuento() != null) {
                        nuevo.setDescuento(ccpt.getDescuento());
                    }

                    Impuestos imps = ccpt.getImpuestos();
                    if (imps != null) {
                        if (imps.getTrasladado() != null) {
                            nuevo.setImpuestoTrasladadoIva(imps.getTrasladado().getIva());
                            nuevo.setImpuestoTrasladadoIeps(imps.getTrasladado().getIeps());
                        }
                        if (imps.getRetencion() != null) {
                            nuevo.setImpuestoRetenidoIsr(imps.getRetencion().getIsr());
                            nuevo.setImpuestoRetenidoIva(imps.getRetencion().getIva());
                            nuevo.setImpuestoRetenidoIeps(imps.getRetencion().getIeps());
                        }
                    }
                    detallesXMLRepo.save(nuevo);
                });
            }
        }
    }




    /**
     * Method auxiliar para guardar la relación entre UUIDs y obtener el ID inmediatamente.
     */
    private Long guardarJerarquiaInterna(String uuidOrigen, String uuidDestino, String tipoRelacion) {

        Optional<JerarquiaCFDI> existente = jerarquiaCFDIRepo
                .findByUuidOrigenAndUuidRelacion(uuidOrigen, uuidDestino);

        if (existente.isPresent()) {
            return existente.get().getIdJerarquiaCfdi();
        }

        asegurarExistenciaEnCatalogo(uuidOrigen);
        asegurarExistenciaEnCatalogo(uuidDestino);

        JerarquiaCFDI jerarquia = new JerarquiaCFDI();
        jerarquia.setIdCatalogoCfdi(uuidOrigen);
        jerarquia.setIdCatalogoCfdiSuperior(uuidDestino);
        jerarquia.setIdTipoRelacionCfdi(tipoRelacion);

        try {
            JerarquiaCFDI guardado = jerarquiaCFDIRepo.save(jerarquia);
            return guardado.getIdJerarquiaCfdi();
        } catch (DataIntegrityViolationException e) {
            return jerarquiaCFDIRepo.findByUuidOrigenAndUuidRelacion(uuidOrigen, uuidDestino)
                    .map(JerarquiaCFDI::getIdJerarquiaCfdi)
                    .orElseThrow(() -> new RuntimeException("Error al recuperar jerarquía existente"));
        }
    }


    private void asegurarExistenciaEnCatalogo(String uuid) {
        if (catalogoCFDIRepo.existPorUUID(uuid) == 0) {
            CatalogoCFDI nuevo = new CatalogoCFDI();
            nuevo.setIdCatalogoCfdi(uuid);
            nuevo.setEstatus(0);
            catalogoCFDIRepo.saveAndFlush(nuevo);
        }
    }



    /**
     * Guarda un pago genérico cuando no tiene documentos relacionados
     */
    private void guardarDetallePagoGeneral(Pago pago, Long id) {
        DetallesXML nuevo = new DetallesXML();
        nuevo.setIdDatoCfdiXml(id);
        nuevo.setProducto("Pago General / Anticipo");
        nuevo.setIdClaveProductoServicio("84111506");
        nuevo.setIdUnidadMedida("ACT");
        nuevo.setCantidad(BigDecimal.ONE);
        nuevo.setPrecioUnitario(pago.getMonto());
        nuevo.setSubtotal(pago.getMonto());
        nuevo.setTotal(pago.getMonto());
        detallesXMLRepo.save(nuevo);
    }


    private void calcularImpuestosDePago(DetallesXML nuevo, ImpuestosP impuestosPago) {
        if (impuestosPago != null) {
            if (impuestosPago.getTrasladosP() != null && impuestosPago.getTrasladosP().getTrasladoP() != null) {
                for (TrasladoP t : impuestosPago.getTrasladosP().getTrasladoP()) {
                    if ("002".equals(t.getImpuestoP())) { // IVA
                        BigDecimal actual = nuevo.getImpuestoTrasladadoIva() != null ? nuevo.getImpuestoTrasladadoIva() : BigDecimal.ZERO;
                        nuevo.setImpuestoTrasladadoIva(actual.add(t.getImporteP()));
                    }
                    if ("003".equals(t.getImpuestoP())) { // IEPS
                        BigDecimal actual = nuevo.getImpuestoTrasladadoIeps() != null ? nuevo.getImpuestoTrasladadoIeps() : BigDecimal.ZERO;
                        nuevo.setImpuestoTrasladadoIeps(actual.add(t.getImporteP()));
                    }
                }
            }

            if (impuestosPago.getRetencionesP() != null && impuestosPago.getRetencionesP().getRetencionP() != null) {
                for (RetencionP r : impuestosPago.getRetencionesP().getRetencionP()) {
                    if ("001".equals(r.getImpuestoP())) { // ISR
                        BigDecimal actual = nuevo.getImpuestoRetenidoIsr() != null ? nuevo.getImpuestoRetenidoIsr() : BigDecimal.ZERO;
                        nuevo.setImpuestoRetenidoIsr(actual.add(r.getImporteP()));
                    }
                    if ("002".equals(r.getImpuestoP())) { // IVA
                        BigDecimal actual = nuevo.getImpuestoRetenidoIva() != null ? nuevo.getImpuestoRetenidoIva() : BigDecimal.ZERO;
                        nuevo.setImpuestoRetenidoIva(actual.add(r.getImporteP()));
                    }
                    if ("003".equals(r.getImpuestoP())) { // IEPS
                        BigDecimal actual = nuevo.getImpuestoRetenidoIeps() != null ? nuevo.getImpuestoRetenidoIeps() : BigDecimal.ZERO;
                        nuevo.setImpuestoRetenidoIeps(actual.add(r.getImporteP()));
                    }
                }
            }
        }
    }


    private void guardarDetallesPagos(CFDI cfdi, Long idHeaderDatosCfdiXml) {
        if (cfdi.getComplemento() == null || cfdi.getComplemento().getPagos() == null) {
            return;
        }

        Totales totalesGlobales = cfdi.getComplemento().getPagos().getTotales();
        List<Pago> listaPagos = cfdi.getComplemento().getPagos().getPago();
        if (listaPagos != null) {
            for (Pago pagoXml : listaPagos) {
                DatosPago nuevoPago = new DatosPago();
                nuevoPago.setIdDatoCfdiXml(idHeaderDatosCfdiXml);


                nuevoPago.setFechaPago(convertirFechaSAT(pagoXml.getFechaPago()));
                nuevoPago.setFormaPago(pagoXml.getFormaDePagoP().toString());
                nuevoPago.setMetodoPago("PUE");
                nuevoPago.setMoneda(pagoXml.getMonedaP());
                nuevoPago.setMonto(pagoXml.getMonto());
                nuevoPago.setTotal(pagoXml.getMonto());
                if (totalesGlobales != null && listaPagos.size() == 1) {
                     nuevoPago.setImpuestosTrasladadoIva(
                            totalesGlobales.getTotalTrasladosImpuestoIVA16() != null
                                    ? totalesGlobales.getTotalTrasladosImpuestoIVA16()
                                    : BigDecimal.ZERO
                    );


                    nuevoPago.setImpuestosTrasladadoIeps(BigDecimal.ZERO);// Checar si vienen IEPS

                    nuevoPago.setImpuestosRetenidoIva(
                            totalesGlobales.getTotalRetencionesIVA() != null
                                    ? totalesGlobales.getTotalRetencionesIVA()
                                    : BigDecimal.ZERO
                    );
                    nuevoPago.setImpuestosRetenidoIeps(
                            totalesGlobales.getTotalRetencionesIEPS() != null
                                    ? totalesGlobales.getTotalRetencionesIEPS()
                                    : BigDecimal.ZERO
                    );

                } else {
                    nuevoPago.setImpuestosTrasladadoIva(BigDecimal.ZERO);
                }

                // Guardar en Base de Datos
                datosPagoRepository.save(nuevoPago);
            }
        }
    }

    /**
     * Helper para convertir la fecha String del XML (2024-02-14T12:00:00)
     * a Timestamp SQL.
     */
    private Timestamp convertirFechaSAT(String fechaXml) {
        if (fechaXml == null) return null;
        try {
            String fechaSql = fechaXml.replace("T", " ");
            return Timestamp.valueOf(fechaSql);
        } catch (Exception e) {
            return null;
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