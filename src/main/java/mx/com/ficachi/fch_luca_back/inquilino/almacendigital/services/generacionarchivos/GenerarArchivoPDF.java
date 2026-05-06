package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.generacionarchivos;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.annotation.PostConstruct;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.DoctoRelacionado;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.Pago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos.Concepto;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CfdiRelacionados;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.TiposRelacionCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml.CFDIService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml.ConexionSAT;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoFormaPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoUsoCFDIRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.DomicilioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml.CFDIServiceImpl.convertirFileAInputStream;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class GenerarArchivoPDF {

    private final EmpresaRepository empresaRepository;
    private final CatalogoUsoCFDIRepository catalogoUsoCFDIRepository;
    private final CatalogoFormaPagoRepository catalogoFormaPagoRepository;
    private final TipoRegimenRepository tipoRegimenRepository;
    private final DomicilioRepository domicilioRepository;
    private final TiposRelacionCFDIRepository tiposRelacionCFDIRepository;
    private final DatosCFDIXMLRepository datosCFDIRepository;
    private final ArchivoRepository archivoRepository;
    private final ConexionSAT conexionSAT;
    private final CFDIService cfdiServ;
    private final HeaderFooterPDF headerFooterPDF;

    protected Logger logr = Logger.getLogger(GenerarArchivoPDF.class.getName());

    @Autowired
    public GenerarArchivoPDF(EmpresaRepository empresaRepository, CatalogoUsoCFDIRepository catalogoUsoCFDIRepository,
                             CatalogoFormaPagoRepository catalogoFormaPagoRepository, TipoRegimenRepository tipoRegimenRepository,
                             DomicilioRepository domicilioRepository, HeaderFooterPDF headerFooterPDF,
                             TiposRelacionCFDIRepository tiposRelacionCFDIRepository,
                             ConexionSAT conexionSAT,
                             CFDIService cfdiServ,
                             DatosCFDIXMLRepository datosCFDIRepository,
                             ArchivoRepository archivoRepository) {
        this.empresaRepository = empresaRepository;
        this.catalogoUsoCFDIRepository = catalogoUsoCFDIRepository;
        this.catalogoFormaPagoRepository = catalogoFormaPagoRepository;
        this.tipoRegimenRepository = tipoRegimenRepository;
        this.domicilioRepository = domicilioRepository;
        this.headerFooterPDF = headerFooterPDF;
        this.tiposRelacionCFDIRepository = tiposRelacionCFDIRepository;
        this.conexionSAT = conexionSAT;
        this.cfdiServ = cfdiServ;
        this.datosCFDIRepository = datosCFDIRepository;
        this.archivoRepository = archivoRepository;
    }

    //Bases de fuentes
    BaseFont opnSsNegrita;
    BaseFont opnSsNormal;

    //Fuentes
    protected Font smallSpaceFont;
    protected Font opnS6;
    protected Font opnS8;
    protected Font opnS8N;
    protected Font opnS9;
    protected Font opnS10;
    protected Font opnS10N;
    protected Font opnS9N;
    protected Font opnS9R;
    protected Font opnS9RN;
    protected Font opnS9WN;
    protected Font openSans9SemiBold;
    protected Font openSans9Bold;
    protected Font openSans8Bold;
    protected float widthPtage = 100.0f;

    private String tipoComprobante;
    private String razonSocial;
    private String emisor;
    private String rfcEmisor;
    private String uuid;
    private String fechaEmision;
    private String codigoPostal;
    private String regimenFiscal;
    private String serieFolio;
    private String formaDePago;
    private String metodoDePago;
    private String moneda;
    private String receptor;
    private String rfcReceptor;
    private String domicilioEmpresaActual;
    private String usoCFDI;
    private String subTotal;
    private String trasladado;
    private String retenido;
    private String descuento;
    private String total;
    private List<Map<String, String>> productos;
    private List<Map<String, String>> cfdiRelacionados;

    //Datos Incidencias
    private List<Map<String, String>> incidencias;
    private String nombreArchivo;
    private String periodo;
    private String ejercicio;

    private List<Map<String, Object>> pagos;
    private final Set<String> montos = Set.of("Precio U.", "Desc. Unitario", "Importe", "Saldo Anterior", "Pago", "Saldo Insoluto");

    //Estilos de Bordes de las celdas
    public static final int BORDER_ALL_EXCEPT_LEFT = Rectangle.TOP | Rectangle.BOTTOM | Rectangle.RIGHT;
    public static final int BORDER_ALL_EXCEPT_RIGHT = Rectangle.TOP | Rectangle.BOTTOM | Rectangle.LEFT;

    //Colores
    protected BaseColor blanco = new BaseColor(255, 255, 255);
    protected BaseColor grisOscuro = new BaseColor(132, 150, 176);
    protected BaseColor grisAzuladoClaro = new BaseColor(213, 220, 228);

    @PostConstruct
    public void init() {
        try {
            InputStream openSansRegular = new ClassPathResource("fonts/OpenSans-Regular.ttf").getInputStream();
            InputStream openSansBold = new ClassPathResource("fonts/OpenSans-Bold.ttf").getInputStream();

            byte[] regularBytes = openSansRegular.readAllBytes();
            byte[] boldBytes = openSansBold.readAllBytes();

            opnSsNormal = BaseFont.createFont("OpenSans-Regular.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, regularBytes, null);
            opnSsNegrita = BaseFont.createFont("OpenSans-Bold.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, boldBytes, null);

            smallSpaceFont = new Font(opnSsNormal, 3f, Font.NORMAL);
            opnS6 = new Font(opnSsNormal, 6f, Font.NORMAL);
            opnS8 = new Font(opnSsNormal, 8f, Font.NORMAL);
            opnS9 = new Font(opnSsNormal, 9f, Font.NORMAL);
            opnS10 = new Font(opnSsNormal, 10f, Font.NORMAL);
            opnS10N = new Font(opnSsNegrita, 10f, Font.NORMAL);
            opnS8N = new Font(opnSsNegrita, 8f, Font.NORMAL);
            opnS9N = new Font(opnSsNegrita, 9f, Font.NORMAL);
            openSans8Bold = new Font(opnSsNegrita, 8f, Font.NORMAL);
            openSans9Bold = new Font(opnSsNegrita, 9f, Font.NORMAL);
            opnS9R = new Font(opnSsNormal, 9f, Font.NORMAL, BaseColor.RED);
            opnS9RN = new Font(opnSsNegrita, 9f, Font.NORMAL, BaseColor.RED);
            opnS9WN = new Font(opnSsNegrita, 9f, Font.NORMAL, BaseColor.WHITE);
            openSans9SemiBold = new Font(opnSsNegrita, 9f, Font.NORMAL);

        } catch (DocumentException | IOException e) {
            logr.severe("Error al cargar fuentes para PDF" + e.getMessage());
        }
    }

    /**
     * Metodo que extrae la información del CFDI para generar el PDF con la representación de la factura
     *
     * @param cfdi el objeto que contiene toda la información del CFDI
     */
    private void extraerInformacion(CFDI cfdi) {
        razonSocial = empresaRepository.obtenerRazonSocialConRegimenSocietario(TenantContext.getCurrentTenant());
        emisor = cfdi.getEmisor().getNombre();
        tipoComprobante = cfdi.getTipoDeComprobante();
        tipoComprobante = switch (tipoComprobante) {
            case "I" -> "I - Ingreso";
            case "E" -> "E - Egreso";
            default -> "P - Pago";
        };
        rfcEmisor = cfdi.getEmisor().getRfc();
        uuid = cfdi.getComplemento() != null && cfdi.getComplemento().getTimbreFiscalDigital() != null ?
                cfdi.getComplemento().getTimbreFiscalDigital().getUuid() : "";
        fechaEmision = cfdi.getFecha() != null ? cfdi.getFecha().toString() : "";
        fechaEmision = Utilities.porcesarFechasCFDI(fechaEmision);
        codigoPostal = cfdi.getLugarExpedicion() != null ? String.valueOf(cfdi.getLugarExpedicion()) : "";
        serieFolio = combinarSerieFolio(cfdi.getSerie(), cfdi.getFolio());
        int regimenFiscalId = Integer.parseInt(cfdi.getEmisor().getRegimen());
        regimenFiscal = tipoRegimenRepository.obtenerRegimenFiscal(regimenFiscalId) != null ?
                tipoRegimenRepository.obtenerRegimenFiscal(regimenFiscalId) : "";
        formaDePago = obtenerFormaDePago(cfdi);
        metodoDePago = obtenerMetodoPago(cfdi);
        moneda = cfdi.getMoneda();
        receptor = cfdi.getReceptor().getNombre();
        rfcReceptor = cfdi.getReceptor().getRfc();
        long idEmpresaActual = empresaRepository.obtenerEmpresaPorUrl(TenantContext.getCurrentTenant());
        domicilioEmpresaActual = domicilioRepository.obtenerDomicilio(idEmpresaActual);
        usoCFDI = obtenerUSOCFDI(cfdi);

        if (!tipoComprobante.equals("P - Pago")) {
            obtenerValoresIngresosEgresos(cfdi);
        } else {
            obtenerValoresPagos(cfdi);
        }
    }

    /**
     * Metodo auxiliar que obtiene la informacion especificamente de los CFDI cuyo tipo de comprobante es Ingreso o Egreso
     *
     * @param cfdi el objeto que contiene toda la información del CFDI
     */
    private void obtenerValoresIngresosEgresos(CFDI cfdi) {
        subTotal = Utilities.formatoPesos.format(cfdi.getSubTotal() != null ?
                cfdi.getSubTotal() : BigDecimal.ZERO);

        total = Utilities.formatoPesos.format(cfdi.getTotal() != null ?
                cfdi.getTotal() : BigDecimal.ZERO);

        BigDecimal totalTraslado = BigDecimal.ZERO;
        BigDecimal totalRetenido = BigDecimal.ZERO;

        if (cfdi.getConcepto() == null || cfdi.getConcepto().getValores() == null) return;

        for (Concepto concepto : cfdi.getConcepto().getValores()) {
            if (concepto.getImpuestos() == null) continue;

            if (concepto.getImpuestos().getTrasladado() != null &&
                    concepto.getImpuestos().getTrasladado().getTotal() != null) {
                totalTraslado = totalTraslado.add(concepto.getImpuestos().getTrasladado().getTotal());
            }
            if (concepto.getImpuestos().getRetencion() != null &&
                    concepto.getImpuestos().getRetencion().getTotal() != null) {
                totalRetenido = totalRetenido.add(concepto.getImpuestos().getRetencion().getTotal());
            }
        }

        trasladado = Utilities.formatoPesos.format(totalTraslado);
        retenido = Utilities.formatoPesos.format(totalRetenido);
        obtenerListaProductos(cfdi);
        List<CfdiRelacionados> relacionados = cfdi.getCfdiRelacionados();
        if (relacionados != null && !relacionados.isEmpty()) {
            obtenerListaCFDIsRelacionados(relacionados);
            return;
        }

        cfdiRelacionados = Collections.emptyList();

    }

    /**
     * En caso de que el CFDI tenga CFDI relacionados, se obtienen sus datos para incluirlos en la representación
     *
     * @param relacionados la lista de CFDI relacionados de donde se obtendrán los datos
     */
    private void obtenerListaCFDIsRelacionados(List<CfdiRelacionados> relacionados) {
        int num;
        cfdiRelacionados = new ArrayList<>();
        num = 1;
        for (CfdiRelacionados cfdiRelacionado : relacionados) {
            Map<String, String> cfdis = new HashMap<>();
            String uuidRelacionado = cfdiRelacionado.getRelacionado() != null &&
                    cfdiRelacionado.getRelacionado().getUuid() != null ?
                    cfdiRelacionado.getRelacionado().getUuid() : "";

            String tipoRelacion = Utilities.valorOEmpty(cfdiRelacionado.getTipoRelacion());
            tipoRelacion = tiposRelacionCFDIRepository.obtenerTipoRelacion(tipoRelacion);
            cfdis.put("num", String.valueOf(num));
            cfdis.put("uuidRelacionado", uuidRelacionado);
            cfdis.put("tipoRelacion", tipoRelacion);
            cfdiRelacionados.add(cfdis);
            num++;
        }
    }

    /**
     * Metodo auxiliar que obtiene la lista de productos de un CFDI para ingresarlos en la representación
     *
     * @param cfdi el objeto que contiene toda la información del CFDI
     */
    private void obtenerListaProductos(CFDI cfdi) {
        BigDecimal totalDescuentoValor;
        productos = new ArrayList<>();
        int num = 1;
        totalDescuentoValor = BigDecimal.ZERO;
        if (cfdi.getConcepto() != null && cfdi.getConcepto().getValores() != null) {
            for (Concepto concepto : cfdi.getConcepto().getValores()) {
                Map<String, String> producto = new HashMap<>();
                BigDecimal descuentoProducto = Utilities.valorOBigDecimalZero(concepto.getDescuento());
                producto.put("num", String.valueOf(num));
                producto.put("nombreProducto", Utilities.valorOEmpty(concepto.getDescripcion()));
                producto.put("medida", Utilities.valorOEmpty(concepto.getClaveUnidad()));
                producto.put("clave", Utilities.valorOEmpty(concepto.getClaveProdServ()));
                producto.put("cantidad", concepto.getCantidad() != null ? concepto.getCantidad().toString() : "0");
                producto.put("precioU", Utilities.formatoPesos.format(Utilities.valorOBigDecimalZero(concepto.getValorUnitario())));
                producto.put("totalProd", Utilities.formatoPesos.format(Utilities.valorOBigDecimalZero(concepto.getTotal())));
                producto.put("descuento", Utilities.formatoPesos.format(descuentoProducto));
                totalDescuentoValor = totalDescuentoValor.add(descuentoProducto);
                productos.add(producto);
                descuento = Utilities.formatoPesos.format(totalDescuentoValor);
                num++;
            }
        }
    }

    /**
     * Metodo para obtener los datos de un CFDI cuyo tipo de comprobante es Pago
     *
     * @param cfdi el objeto que contiene toda la información del CFDI
     */
    private void obtenerValoresPagos(CFDI cfdi) {
        pagos = new ArrayList<>();
        List<Pago> pagosXML = cfdi.getComplemento().getPagos().getPago();
        pagosXML = procesarListaPagos(pagosXML);
        for (Pago pago : pagosXML) {
            Map<String, Object> map = new HashMap<>();
            String fechaPago = Utilities.valorOEmpty(pago.getFechaPago());
            fechaPago = Utilities.porcesarFechasCFDI(fechaPago);
            map.put("rfcEmisorCtaOrd", Utilities.valorOEmpty(pago.getRfcEmisorCtaOrd()));
            map.put("rfcEmisorCtaBen", Utilities.valorOEmpty(pago.getRfcEmisorCtaBen()));
            map.put("numOperacion", Utilities.valorOEmpty(pago.getNumOperacion()));
            map.put("nomBanco", Utilities.valorOEmpty(pago.getNomBancoOrdExt()));
            map.put("ctaBeneficiario", Utilities.valorOEmpty(pago.getCtaBeneficiario()));
            map.put("fechaPago", fechaPago);
            map.put("ctaOrdenante", Utilities.valorOEmpty(pago.getCtaOrdenante()));
            map.put("moneda", Utilities.valorOEmpty(pago.getMonedaP()));
            String tipoCambioString = pago.getTipoCambioP() != null ? pago.getTipoCambioP() : null;
            BigDecimal tipoCambio = tipoCambioString != null ? BigDecimal.valueOf(Double.parseDouble(tipoCambioString)) : BigDecimal.ZERO;
            map.put("tipoCambio", Utilities.formatoPesos.format(tipoCambio));
            String formaPagoCodigo = pago.getFormaDePagoP() != null ? pago.getFormaDePagoP() : "99";
            String formaPagoDescripcion = catalogoFormaPagoRepository.obtenerFormaPago(formaPagoCodigo);
            map.put("formaPago", Utilities.valorOEmpty(formaPagoDescripcion));
            map.put("monto", Utilities.formatoPesos.format(pago.getMonto()));
            map.put("doctosRelacionados", pago.getDoctoRelacionado());
            pagos.add(map);
        }
    }

    /**
     * Metodo auxiliar que obtiene los datos de la lista de pagos de un CFDI
     *
     * @param pagos la lista con los datos de los pagos de un CFDI
     * @return retorna la lista de pagos agrupados
     */
    public List<Pago> procesarListaPagos(List<Pago> pagos) {
        Map<String, Pago> pagosAgrupados = new HashMap<>();

        for (Pago pago : pagos) {
            String key = (Utilities.valorOEmpty(pago.getRfcEmisorCtaOrd())) + "||" +
                    (Utilities.valorOEmpty(pago.getRfcEmisorCtaBen())) + "||" +
                    (Utilities.valorOEmpty(pago.getNumOperacion())) + "||" +
                    (Utilities.valorOEmpty(pago.getNomBancoOrdExt())) + "||" +
                    (Utilities.valorOEmpty(pago.getCtaBeneficiario())) + "||" +
                    (Utilities.valorOEmpty(pago.getFechaPago())) + "||" +
                    (Utilities.valorOEmpty(pago.getCtaOrdenante())) + "||" +
                    (Utilities.valorOEmpty(pago.getMonedaP())) + "||" +
                    (Utilities.valorOEmpty(pago.getTipoCambioP())) + "||" +
                    (Utilities.valorOEmpty(String.valueOf(pago.getFormaDePagoP())));

            Pago existingPago = pagosAgrupados.get(key);

            if (existingPago == null) {
                if (pago.getMonto() == null) {
                    pago.setMonto(BigDecimal.ZERO);
                }
                pagosAgrupados.put(key, pago);

            } else {
                BigDecimal montoActual = pago.getMonto();
                montoActual = Utilities.valorOBigDecimalZero(montoActual);

                BigDecimal montoExistente = existingPago.getMonto();
                montoExistente = Utilities.valorOBigDecimalZero(montoExistente);

                existingPago.setMonto(montoExistente.add(montoActual));

                if (pago.getDoctoRelacionado() != null) {
                    existingPago.getDoctoRelacionado().addAll(pago.getDoctoRelacionado());
                }
            }
        }
        return new ArrayList<>(pagosAgrupados.values());
    }

    /**
     * Metodo que lee el CFDI cuyo "advertencia" es 1, lo procesa y obtiene la informacion de las incidencias para
     * generar un reporte
     *
     * @param esPDF booleano para indicar si es un reporte en PDF o no para saber como devolver la informacion
     * @return retorna la informacion de las incidencias
     */
    public Map<String, Object> obtenerIncidencias(boolean esPDF) {
        Map<String, Object> resultados = new HashMap<>(conexionSAT.obtenerResultadosHilos());
        long idEmpresaActual = empresaRepository.obtenerEmpresaPorUrl(TenantContext.getCurrentTenant());
        domicilioEmpresaActual = domicilioRepository.obtenerDomicilio(idEmpresaActual);
        periodo = (String) resultados.get("month");
        ejercicio = (String) resultados.get("year");

        List<String> invalidos = (List<String>) resultados.get(CADENA_INVALIDOS);

        if (invalidos == null || invalidos.isEmpty()) return Collections.emptyMap();

        Set<String> archivosUnicos = new HashSet<>();
        incidencias = new ArrayList<>();

        for (String invalidEntry : invalidos) {
            Map<String, String> incidenciaPorArchivo = new HashMap<>();

            int startIndexArchivo = invalidEntry.toLowerCase().indexOf(CADENA_ABRIR_STRING) + 1;
            int endIndexArchivo = invalidEntry.toLowerCase().indexOf(CADENA_CERRAR_STRING);

            String archivo = "N/A";
            if (endIndexArchivo != -1 && endIndexArchivo > startIndexArchivo) {
                archivo = invalidEntry.substring(startIndexArchivo + 7, endIndexArchivo);
            }

            archivosUnicos.add(archivo);
            incidenciaPorArchivo.put(CADENA_ARCHIVO, archivo);

            String incidencia = "";
            if (endIndexArchivo != -1 && endIndexArchivo + 8 < invalidEntry.length()) {
                incidencia = invalidEntry.substring(endIndexArchivo + 9).trim();
            }

            incidenciaPorArchivo.put(CADENA_INCIDENCIA, incidencia);
            incidencias.add(incidenciaPorArchivo);
        }
        this.nombreArchivo = archivosUnicos.size() == 1 ? archivosUnicos.iterator().next() : null;

        if (!esPDF) {
            Map<String, Object> incidenciasMap = new HashMap<>();
            incidenciasMap.put(CADENA_INCIDENCIA, incidencias);
            incidenciasMap.put(CADENA_ARCHIVO, archivosUnicos);
            incidenciasMap.put(CADENA_EJERCICIO, ejercicio);
            incidenciasMap.put(CADENA_PERIODO, periodo);
            return incidenciasMap;
        }
        return Collections.emptyMap();
    }

    /**
     * Metodo encargado de generar el reporte de incidencias en formato PDF
     *
     * @param archivoGuardado booleano para indicar si se va a generar el reporte con un archivo guardado en la BD o uno recien subido
     * @param mes             el mes en el que se va a generar el reporte
     * @param anio            el anio en el que se va a generar el reporte
     * @param idDetalleXML    el id del detalle del xml del cual se va a generar el reporte
     * @return retorna el reporte de con las incidencias de uno o más CDFI recien subidos o guardados en la BD
     * @throws DocumentException tira una excepcion si no se puede generar el PDF
     * @throws IOException       tira una excepcion si no se puede generar el PDF
     */
    public byte[] generarIncidenciasPDF(boolean archivoGuardado, String mes, String anio,
                                        Integer idDetalleXML) throws DocumentException, IOException {

        if (!archivoGuardado) {
            obtenerIncidencias(true);
        } else {
            obtenerIncidenciasArchivosGuardados(idDetalleXML, mes, anio, 1);
        }

        Document document = new Document(
                PageSize.LETTER,
                Utilities.convertCmToPoints(0.5f),
                Utilities.convertCmToPoints(0.44f),
                Utilities.convertCmToPoints(2.4f),
                Utilities.convertCmToPoints(1.3f)
        );

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = PdfWriter.getInstance(document, baos);
        headerFooterPDF.setPeriodo(this.periodo);
        headerFooterPDF.setEjercicio(this.ejercicio);
        headerFooterPDF.setFechaDescarga(Utilities.convertirFecha(String.valueOf(LocalDate.now())));
        headerFooterPDF.setNombreEmpresa(this.razonSocial);
        headerFooterPDF.setEsReporte(true);
        writer.setPageEvent(headerFooterPDF);
        document.open();

        try {
            estructuraIncidencias(document);
        } catch (DocumentException e) {
            throw new DocumentException(MENSAJE_ERROR_CONCATENADO_CFDI_REPORTE_PDF + e.getMessage());
        } finally {
            document.close();
            writer.close();
        }
        return baos.toByteArray();
    }

    /**
     * Genera el cuerpo del reporte de incidencias cuando es más de un archivo el cual tiene incidencias
     *
     * @param document el documento en el que se va a generar el reporte
     * @throws DocumentException tira una excepcion si no se puede generar el PDF
     */
    private void estructuraIncidencias(Document document) throws DocumentException {
        // Espacio al inicio
        try {
            if (this.nombreArchivo != null) {
                estructuraIncidenciasUnArchivo(document);
                return;
            }
            Paragraph menasaje = new Paragraph();
            menasaje.setSpacingAfter(5f); // Opcional

            Chunk chunkTexto1 = new Chunk("A continuación, se detallan los ", opnS10);
            menasaje.add(chunkTexto1);

            Chunk chunkErroresN = new Chunk("errores ", opnS10N);
            menasaje.add(chunkErroresN);

            Chunk chunkTexto2 = new Chunk("o ", opnS10);
            menasaje.add(chunkTexto2);

            Chunk chunkInconsistenciasN = new Chunk("inconsistencias ", opnS10N);
            menasaje.add(chunkInconsistenciasN);
            document.add(menasaje);

            Chunk chunkTexto3 = new Chunk("encontradas en el archivo cargado. " +
                    "Por favor, revise cada punto y asegúrese de que los archivos sean del tipo y formato adecuados.", opnS10);
            menasaje.add(chunkTexto3);
            document.add(new Paragraph(" ", smallSpaceFont));

            document.add(new Paragraph("DETALLE DE ERRORES", opnS9N));
            document.add(new Paragraph(" ", smallSpaceFont));
            document.add(createDetalleErrores(this.incidencias));
        } catch (Exception e) {
            throw new DocumentException(MENSAJE_ERROR_CONCATENADO_CFDI_REPORTE_PDF + e.getMessage());
        }
    }

    /**
     * Genera el cuerpo del reporte de incidencias cuando es un archivo el cual tiene incidencias
     *
     * @param document el documento en el que se va a generar el reporte
     * @throws DocumentException tira una excepcion si no se puede generar el PDF
     */
    private void estructuraIncidenciasUnArchivo(Document document) throws DocumentException {
        // Espacio al inicio
        try {
            Paragraph archivoParrafo = new Paragraph();
            archivoParrafo.setSpacingAfter(5f);

            Chunk chunkLabel = new Chunk("Archivo: ", opnS10N);
            archivoParrafo.add(chunkLabel);

            Chunk chunkArchivo = new Chunk(this.nombreArchivo, opnS10);
            archivoParrafo.add(chunkArchivo);

            document.add(archivoParrafo);
            document.add(new Paragraph(" ", smallSpaceFont));

            Paragraph menasaje = new Paragraph();
            menasaje.setSpacingAfter(5f);

            Chunk chunckTexto1 = new Chunk("A continuación, se detallan los ", opnS10);
            menasaje.add(chunckTexto1);

            Chunk chunkErroresN = new Chunk("errores ", opnS10N);
            menasaje.add(chunkErroresN);

            Chunk chunckTexto2 = new Chunk("o ", opnS10);
            menasaje.add(chunckTexto2);

            Chunk chunkInconsistenciasN = new Chunk("inconsistencias ", opnS10N);
            menasaje.add(chunkInconsistenciasN);
            document.add(menasaje);

            Chunk chunckTexto3 = new Chunk("encontradas en el archivo cargado.", opnS10);
            menasaje.add(chunckTexto3);

            document.add(new Paragraph("DETALLE DE ERRORES", opnS9N));
            document.add(new Paragraph(" ", smallSpaceFont));
            document.add(createDetalleErroresUnArchivo(this.incidencias));
        } catch (DocumentException e) {
            throw new DocumentException(MENSAJE_ERROR_CONCATENADO_CFDI_REPORTE_PDF + e.getMessage());
        }
    }

    /**
     * Genera la tabla que contiene el detalle de los errores en el reporte
     *
     * @param incidencias la lista de incidencias que tienen los archivos
     * @return la tabla con la información de los errores dentro del reporte
     */
    private PdfPTable createDetalleErrores(List<Map<String, String>> incidencias) {
        // #, UUID, Tipo de Relación
        PdfPTable table = new PdfPTable(new float[]{0.3f, 5.0f, 5.0f});

        table.setWidthPercentage(widthPtage);
        table.setSpacingAfter(5f);
        // Header
        table.addCell(createHeaderCell("#", grisAzuladoClaro));
        table.addCell(createHeaderCell("Archivo", grisAzuladoClaro));
        table.addCell(createHeaderCell("Tipo de Error", grisAzuladoClaro));

        // Rows
        if (incidencias != null && !incidencias.isEmpty()) {
            for (int i = 0; i < incidencias.size(); i++) {
                Map<String, String> incidencia = incidencias.get(i);
                table.addCell(createContentCell(String.valueOf(i + 1), opnS9N,
                        Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                table.addCell(createContentCell(" " + incidencia.get(CADENA_ARCHIVO), opnS9,
                        Element.ALIGN_LEFT, blanco, Rectangle.BOX));
                String error = incidencia.get(CADENA_INCIDENCIA);
                error = Character.toUpperCase(error.charAt(0)) + error.substring(1);
                table.addCell(createContentCellWithBold(" " + CADENA_EL_ARCHIVO + error, opnS9, opnS9N,
                        Element.ALIGN_LEFT, blanco, Rectangle.BOX));
            }
        }
        return table;
    }

    /**
     * Genera la tabla que contiene el detalle de los errores en el reporte cuando es solo un archivo
     *
     * @param incidencias la lista de incidencias que tiene el archivo
     * @return la tabla con la información de los errores dentro del reporte
     */
    private PdfPTable createDetalleErroresUnArchivo(List<Map<String, String>> incidencias) {
        // #, UUID, Tipo de Relación
        PdfPTable table = new PdfPTable(new float[]{0.3f, 10.0f});
        table.setWidthPercentage(widthPtage);
        table.setSpacingAfter(5f);
        // Header
        table.addCell(createHeaderCell("#", grisAzuladoClaro));

        table.addCell(createHeaderCell("Tipo de Error", grisAzuladoClaro));

        // Rows
        if (incidencias != null && !incidencias.isEmpty()) {
            for (int i = 0; i < incidencias.size(); i++) {
                Map<String, String> incidencia = incidencias.get(i);
                table.addCell(createContentCell(String.valueOf(i + 1), opnS9N, Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                String error = incidencia.get(CADENA_INCIDENCIA);
                if (error.startsWith(", ")) {
                    error = error.replaceFirst(",\\s*", ""); // Elimina la coma y espacio inicial
                }
                error = Character.toUpperCase(error.charAt(0)) + error.substring(1); // Capitaliza primera letra
                table.addCell(createContentCellWithBold(" " + error, opnS9, opnS9N, Element.ALIGN_LEFT, blanco, Rectangle.BOX));
            }
        }
        return table;
    }

    /**
     * Metodo para generar la representación de un CFDI en formato PDF
     *
     * @param cfdi el objeto que contiene la información del CFDI del cual se quiere generar la representación
     * @return retorna la representación del CFDI en formato PDF
     * @throws DocumentException tira una DocumentException en caso de algo falle al generar la representación
     */
    public byte[] generarPDFRepresentacion(CFDI cfdi) throws DocumentException {
        extraerInformacion(cfdi);
        Document document = new Document(
                PageSize.LETTER,
                Utilities.convertCmToPoints(0.5f),
                Utilities.convertCmToPoints(0.44f),
                Utilities.convertCmToPoints(2.4f),
                Utilities.convertCmToPoints(1.3f));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = PdfWriter.getInstance(document, baos);
        headerFooterPDF.setFolio(this.serieFolio);
        headerFooterPDF.setSolicitante(this.emisor);
        headerFooterPDF.setFecha(this.fechaEmision);
        headerFooterPDF.setTitle("REPRESENTACIÓN DE CFDI");
        headerFooterPDF.setNombreEmpresa(this.razonSocial);
        headerFooterPDF.setDomicilioFiscal(this.domicilioEmpresaActual);
        headerFooterPDF.setRfc(this.rfcEmisor);
        headerFooterPDF.setEsReporte(false);
        writer.setPageEvent(headerFooterPDF);
        document.open();

        try {
            if (tipoComprobante.equals("I - Ingreso") || tipoComprobante.equals("E - Egreso")) {
                estructuraIngresosEgresos(document);
            } else {
                estructuraPagos(document);
            }

        } catch (Exception e) {
            throw new DocumentException("Error al generar el PDF de CFDI: " + e.getMessage());
        } finally {
            document.close();
            writer.close();
        }
        return baos.toByteArray();
    }

    /**
     * Metodo que genera el cuerpo de la representación de un CFDI que tienen como tipo de comprobante Ingreso o Egreso
     *
     * @param document el documento donde se va a generar la representación
     * @throws DocumentException tira una DocumentException en caso de algo falle al generar el documento dela representación
     */
    private void estructuraIngresosEgresos(Document document) throws DocumentException {
        // Espacio al inicio
        document.add(new Paragraph(" ", smallSpaceFont));
        // Sección 1: DATOS GENERALES
        document.add(createDataTable(
                new String[]{"Emisor:", this.emisor, "RFC:", this.rfcEmisor},
                new String[]{"Tipo de Comprobante:", this.tipoComprobante, "Lugar de Expedición:", this.codigoPostal},
                new String[]{"Régimen Fiscal:", this.regimenFiscal}, // Un solo par, ocupará tod0 el ancho
                new String[]{"UUID:", this.uuid} // Un solo par, ocupará tod0 el ancho
        ));
        document.add(new Paragraph(" ", smallSpaceFont));
        // Bloque de Forma de Pago, Metodo de Pago, Moneda y Serie-Folio
        document.add(createDataTable(
                new String[]{"Forma de Pago:", this.formaDePago, "Serie-Folio:", this.serieFolio},
                new String[]{"Método de Pago:", this.metodoDePago, "Fecha:", this.fechaEmision},
                new String[]{"Moneda:", this.moneda} // Un solo par, ocupará tod0 el ancho
        ));
        document.add(new Paragraph(" ", smallSpaceFont));
        // Sección 2: DATOS DEL CLIENTE
        document.add(createSectionTitle("DATOS DEL CLIENTE", blanco));
        document.add(createDataTable(
                new String[]{"Receptor:", this.receptor, "RFC:", this.rfcReceptor},
                new String[]{"Domicilio:", this.domicilioEmpresaActual}, // Un solo par
                new String[]{"Uso de CFDI:", this.usoCFDI} // Un solo par
        ));

        // Sección 3: IMPORTES (Tabla de Productos)
        document.add(createSectionTitle("IMPORTES", blanco));
        document.add(createItemsTable(this.productos, this.subTotal, this.trasladado, this.retenido, this.total, this.descuento));
        document.add(new Paragraph(" ", opnS9)); // Espacio entre bloques

        // Sección 5: CFDI RELACIONADOS (Opcional)
        if (this.cfdiRelacionados != null && !this.cfdiRelacionados.isEmpty()) {
            document.add(createSectionTitle("CFDI RELACIONADOS", blanco));
            document.add(createRelatedCfdiTable(this.cfdiRelacionados));
            document.add(new Paragraph(" ", opnS9)); // Espacio entre bloques
        }
    }

    /**
     * Metodo que genera el cuerpo de la representación de un CFDI que tienen como tipo de comprobante Pago
     *
     * @param document el documento donde se va a generar la representación
     * @throws DocumentException tira una DocumentException en caso de algo falle al generar el documento dela representación
     */
    private void estructuraPagos(Document document) throws DocumentException {
        // Espacio al inicio
        document.add(new Paragraph(" ", smallSpaceFont));
        // Sección 1: DATOS GENERALES
        document.add(createDataTable(
                new String[]{"Emisor:", this.emisor, "RFC:", this.rfcEmisor},
                new String[]{"Tipo de Comprobante:", this.tipoComprobante, "Serie-Folio:", this.serieFolio},
                new String[]{"Lugar de Expedición:", this.codigoPostal, "Fecha:", this.fechaEmision},
                new String[]{"Régimen Fiscal:", this.regimenFiscal},
                new String[]{"UUID:", this.uuid}
        ));
        document.add(new Paragraph(" ", smallSpaceFont));
        // Sección 2: DATOS DEL CLIENTE
        document.add(createSectionTitle("DATOS DEL CLIENTE", blanco));
        document.add(createDataTable(
                new String[]{"Receptor:", this.receptor, "RFC:", this.rfcReceptor},
                new String[]{"Domicilio:", this.domicilioEmpresaActual}, // Un solo par
                new String[]{"Uso de CFDI:", this.usoCFDI} // Un solo par
        ));

        document.add(createSectionTitle("PAGOS", blanco));
        for (Map<String, Object> pago : pagos) {
            // Sección 3: IMPORTES (Tabla de Productos)
            document.add(createDatosPagoTable(
                    new String[]{"RFC Emisor Cta. Ordenante:", pago.get("rfcEmisorCtaOrd").toString(),
                            "RFC Emisor Cta. Beneficiario:", pago.get("rfcEmisorCtaBen").toString(), "No. Operación:",
                            pago.get("numOperacion").toString()},
                    new String[]{"Banco Ordenante Ext:", pago.get("nomBanco").toString(), "Cta. Beneficiario:",
                            pago.get("ctaBeneficiario").toString(), "Fecha de Pago:", pago.get("fechaPago").toString()},
                    new String[]{"Cta. Ordenante:", pago.get("ctaOrdenante").toString(), "", "", "Moneda y Tipo:",
                            pago.get("moneda").toString(), "$" + pago.get("tipoCambio").toString()},
                    new String[]{""}
            ));
            document.add(createDatosPagoTableLastRow(
                    new String[]{"Forma de Pago:", pago.get("formaPago").toString(),
                            "Monto:", "$", pago.get("monto").toString()}
            ));
            List<DoctoRelacionado> doctosRelacionados = (List<DoctoRelacionado>) pago.get("doctosRelacionados");
            document.add(createDetallesPagoTable(doctosRelacionados));
            document.add(new Paragraph(" ", smallSpaceFont));
        }
    }

    /**
     * Metodo auxiliar que crea el título de una sección
     * @param title el String del título que llevará esa sección
     * @param bgColor el color de fondo de la sección
     * @return la sección creada
     */
    private PdfPTable createSectionTitle(String title, BaseColor bgColor) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(widthPtage);
        PdfPCell cell = new PdfPCell(new Phrase(" " + title, opnS9N));
        cell.setBackgroundColor(bgColor);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
        return table;
    }

    /**
     * Metodo auxiliar para generar tablas de 2 o 4 celdas con la información general del CFDI cuyo tipo de comprobante sea Ingreso o Egreso
     * dependiendo de la cantidad de pares de etiqueta-valor que se le pase
     * @param rows los pares de etiqueta-valor que ingresarán dentro de la tabla
     * @return retorna la tabla creada
     */
    private PdfPTable createDataTable(String[]... rows) {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(widthPtage);
        table.setSpacingAfter(5f);
        table.getDefaultCell().setBorder(Rectangle.NO_BORDER);

        try {
            // Ajusta las anchuras relativas de las columnas
            table.setWidths(new float[]{2f, 3f, 1f, 1.5f, 3.5f});
        } catch (DocumentException e) {
            logr.log(Level.SEVERE, "Error al establecer el ancho de la tabla en createDataTable: {0}", e.getMessage());
        }

        for (String[] row : rows) {
            if (row.length == 4) { // Dos pares de etiqueta-valor
                BaseColor color = row[0].isBlank() && row[1].isBlank() ? blanco : grisAzuladoClaro;
                table.addCell(whiteCellsContent(row[0], opnS9N, Element.ALIGN_LEFT, Rectangle.NO_BORDER, 1, color));
                table.addCell(whiteCellsContent(row[1], opnS9, Element.ALIGN_LEFT, Rectangle.NO_BORDER, 2, blanco));
                table.addCell(whiteCellsContent(row[2], opnS9N, Element.ALIGN_LEFT, Rectangle.NO_BORDER, 1, grisAzuladoClaro));
                table.addCell(whiteCellsContent(row[3], opnS9, Element.ALIGN_LEFT, Rectangle.NO_BORDER, 1, blanco));
            } else if (row.length == 2) { // Un solo par de etiqueta-valor, ocupando tod0 el ancho
                // Unimos las celdas para que el par ocupe el espacio de 4 columnas (2 por celda)
                table.addCell(whiteCellsContent(row[0], opnS9N, Element.ALIGN_LEFT, Rectangle.NO_BORDER, 1, grisAzuladoClaro));
                table.addCell(whiteCellsContent(row[1], opnS9, Element.ALIGN_LEFT, Rectangle.NO_BORDER, 4, blanco));
            } else {
                logr.log(Level.WARNING, "Longitud de fila inesperada en createDataTable: {0}", row.length);
                table.addCell(whiteCellsContent("Error: Datos de fila inválidos", opnS9R, Element.ALIGN_CENTER, Rectangle.NO_BORDER, 4, blanco));
            }
        }
        return table;
    }

    /**
     * Metodo auxiliar para generar tablas de 7, 6 o 1 celdas con la información general del CFDI cuyo tipo de comprobante sea Pago
     * dependiendo de la cantidad de pares de etiqueta-valor que se le pase
     * @param rows los pares de etiqueta-valor que ingresarán dentro de la tabla
     * @return retorna la tabla creada
     */
    private PdfPTable createDatosPagoTable(String[]... rows) {

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(widthPtage);
        table.getDefaultCell().setBorder(Rectangle.NO_BORDER);

        try {
            table.setWidths(new float[]{2.2f, 1.2f, 2.2f, 1.2f, 1.1f, 0.5f, 1.5f});
            for (int i = 0; i < rows.length; i++) {
                String[] row = rows[i];
                switch (row.length) {
                    case 7 -> {
                        table.addCell(whiteCellsContent(row[0], openSans8Bold, Element.ALIGN_RIGHT, Rectangle.LEFT, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[1], opnS8, Element.ALIGN_JUSTIFIED, Rectangle.NO_BORDER, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[2], openSans8Bold, Element.ALIGN_RIGHT, Rectangle.NO_BORDER, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[3], opnS8, Element.ALIGN_JUSTIFIED, Rectangle.NO_BORDER, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[4], openSans8Bold, Element.ALIGN_RIGHT, Rectangle.NO_BORDER, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[5], opnS8, Element.ALIGN_JUSTIFIED, Rectangle.NO_BORDER, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[6], opnS8, Element.ALIGN_CENTER, Rectangle.RIGHT, 1, grisAzuladoClaro));
                    }
                    case 6 -> {
                        int esquinaIzquierda = Rectangle.LEFT;
                        int esquinaDerecha = Rectangle.RIGHT;
                        int celdasBorde = Rectangle.NO_BORDER;
                        if (i == 0) {
                            esquinaIzquierda = Rectangle.LEFT | Rectangle.TOP;
                            esquinaDerecha = Rectangle.RIGHT | Rectangle.TOP;
                            celdasBorde = Rectangle.TOP;
                        }
                        table.addCell(whiteCellsContent(row[0], openSans8Bold, Element.ALIGN_RIGHT, esquinaIzquierda, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[1], opnS8, Element.ALIGN_JUSTIFIED, celdasBorde, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[2], openSans8Bold, Element.ALIGN_RIGHT, celdasBorde, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[3], opnS8, Element.ALIGN_JUSTIFIED, celdasBorde, 1, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[4], openSans8Bold, Element.ALIGN_RIGHT, celdasBorde, 2, grisAzuladoClaro));
                        table.addCell(whiteCellsContent(row[5], opnS8, Element.ALIGN_JUSTIFIED, esquinaDerecha, 1, grisAzuladoClaro));
                    }
                    case 1 -> table.addCell(whiteCellsContent(" ", smallSpaceFont, Element.ALIGN_LEFT,
                            Rectangle.LEFT | Rectangle.RIGHT, 9, grisAzuladoClaro));

                    default -> logr.log(Level.WARNING, "Longitud de fila inesperada en createDataTable: {}",row.length);
                }
            }
        } catch (Exception e) {
            logr.log(Level.WARNING, "Error al establecer las anchuras de la tabla en createDataTable", e);
        }
        return table;
    }

    /**
     * Genera la tabla de datos de pago con el ultimo par de etiqueta-valor
     * @param rows los pares de etiqueta-valor que ingresarán dentro de la tabla
     * @return retorna la tabla creada
     */
    private PdfPTable createDatosPagoTableLastRow(String[]... rows) {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(widthPtage);
        table.getDefaultCell().setBorder(Rectangle.NO_BORDER);

        try {
            table.setWidths(new float[]{1.2f, 4.4f, 0.6f, 0.2f, 1f});
            for (String[] row : rows) {
                table.addCell(whiteCellsContent(row[0], opnS9N, Element.ALIGN_RIGHT, Rectangle.LEFT | Rectangle.BOTTOM, 1, grisAzuladoClaro));
                table.addCell(whiteCellsContent(row[1], opnS8, Element.ALIGN_LEFT, Rectangle.BOTTOM, 1, grisAzuladoClaro));
                table.addCell(whiteCellsContent(row[2], opnS9N, Element.ALIGN_RIGHT, Rectangle.BOTTOM, 1, grisOscuro));
                table.addCell(whiteCellsContent(row[3], opnS9N, Element.ALIGN_JUSTIFIED, Rectangle.BOTTOM, 1, grisOscuro));
                table.addCell(whiteCellsContent(row[4], opnS9N, Element.ALIGN_LEFT, Rectangle.RIGHT | Rectangle.BOTTOM, 1, grisOscuro));
            }

        } catch (Exception e) {
            logr.log(Level.WARNING, "Error al generar la tabla en createDataTable: {}", e.getMessage());
        }
        return table;
    }

    /**
     * Genera la tabla de los productos o servicos que se incluyen en el CFDI de tipo Ingreso o Egreso
     * @param productos la lista de productos o servicios que contiene el CFDI
     * @param subtotal el subtotal que contiene el CFDI
     * @param trasladado el importe total del impuesto trasladado
     * @param retenido el importe total del impuesto retenido
     * @param total el total que contiene el CFDI
     * @param descuento el importe total del descuento que contiene el CFDI
     * @return retorna la tabla creada
     */
    private PdfPTable createItemsTable(List<Map<String, String>> productos,
                                       String subtotal, String trasladado,
                                       String retenido, String total, String descuento) {

        boolean conDescuento = !descuento.equals("0.00");
        // #, Producto, U. Medida, Clave, Cantidad, Precio U., Importe
        PdfPTable table;

        if (!conDescuento) {
            table = new PdfPTable(new float[]{0.3f, 2.8f, 0.9f, 0.9f, 0.9f, 0.2f, 1.0f, 0.2f, 1.0f});
        } else {
            table = new PdfPTable(new float[]{0.3f, 2.8f, 0.9f, 0.9f, 0.9f, 0.2f, 1.0f, 0.2f, 1.4f, 0.2f, 1.0f});
        }
        table.setWidthPercentage(widthPtage);
        table.setSpacingAfter(5f);

        // Header
        table.addCell(createHeaderCell("#", grisAzuladoClaro));
        table.addCell(createHeaderCell("Producto", grisAzuladoClaro));
        table.addCell(createHeaderCell("U. Medida", grisAzuladoClaro));
        table.addCell(createHeaderCell("Clave", grisAzuladoClaro));
        table.addCell(createHeaderCell("Cantidad", grisAzuladoClaro));
        table.addCell(createHeaderCell(" ", grisAzuladoClaro));
        table.addCell(createHeaderCell("Precio U.", grisAzuladoClaro, Element.ALIGN_LEFT));
        if (conDescuento) {
            table.addCell(createHeaderCell(" ", grisAzuladoClaro));
            table.addCell(createHeaderCell("Desc. Unitario", grisAzuladoClaro, Element.ALIGN_LEFT));
        }
        table.addCell(createHeaderCell(" ", grisAzuladoClaro));
        table.addCell(createHeaderCell("Importe", grisAzuladoClaro, Element.ALIGN_LEFT));

        // Rows
        if (productos != null && !productos.isEmpty()) {
            for (Map<String, String> producto : productos) {
                table.addCell(createContentCell(producto.get("num"), opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                table.addCell(createContentCell(producto.get("nombreProducto"), opnS9, Element.ALIGN_LEFT, blanco, Rectangle.BOX));
                table.addCell(createContentCell(producto.get("medida"), opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                table.addCell(createContentCell(producto.get("clave"), opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                table.addCell(createContentCell(producto.get("cantidad"), opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                table.addCell(createContentCell(" $", opnS9, Element.ALIGN_CENTER, blanco, BORDER_ALL_EXCEPT_RIGHT));
                table.addCell(createContentCell(producto.get("precioU"), opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));
                if (conDescuento) {
                    table.addCell(createContentCell(" $", opnS9, Element.ALIGN_CENTER, blanco, BORDER_ALL_EXCEPT_RIGHT));
                    table.addCell(createContentCell(producto.get("descuento"), opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));
                }
                table.addCell(createContentCell(" $", opnS9, Element.ALIGN_CENTER, blanco, BORDER_ALL_EXCEPT_RIGHT));
                table.addCell(createContentCell(producto.get("totalProd"), opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));
            }
        } else {
            PdfPCell noItemsCell = createContentCell("No hay conceptos para mostrar", opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX);
            noItemsCell.setColspan(7);
            table.addCell(noItemsCell);
        }
        int colspan = conDescuento ? 9 : 7;

        // Subtotal
        PdfPCell subtotalLabelCell = createContentCell("Subtotal:", openSans9SemiBold, Element.ALIGN_RIGHT, blanco, Rectangle.NO_BORDER);
        subtotalLabelCell.setColspan(colspan);
        table.addCell(subtotalLabelCell);
        table.addCell(createContentCell(" $", opnS9, Element.ALIGN_LEFT, blanco, BORDER_ALL_EXCEPT_RIGHT));
        table.addCell(createContentCell(subtotal, opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));

        // Trasladado
        PdfPCell trasladadoLabelCell = createContentCell("Trasladado:", openSans9SemiBold, Element.ALIGN_RIGHT, blanco, Rectangle.NO_BORDER);
        trasladadoLabelCell.setColspan(colspan);
        table.addCell(trasladadoLabelCell);
        table.addCell(createContentCell(" $", opnS9, Element.ALIGN_LEFT, blanco, BORDER_ALL_EXCEPT_RIGHT));
        table.addCell(createContentCell(trasladado, opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));

        // Retenido
        PdfPCell retenidoLabelCell = createContentCell("Retenido:", openSans9SemiBold, Element.ALIGN_RIGHT, blanco, Rectangle.NO_BORDER);
        retenidoLabelCell.setColspan(colspan);
        table.addCell(retenidoLabelCell);
        table.addCell(createContentCell(" $", opnS9, Element.ALIGN_LEFT, blanco, BORDER_ALL_EXCEPT_RIGHT));
        table.addCell(createContentCell(retenido, opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));

        if (conDescuento) {
            // Descuento Total
            PdfPCell descuentoLabelCell = createContentCell("Descuento Total:", openSans9SemiBold, Element.ALIGN_RIGHT, blanco, Rectangle.NO_BORDER);
            descuentoLabelCell.setColspan(9);
            table.addCell(descuentoLabelCell);
            table.addCell(createContentCell(" $", opnS9, Element.ALIGN_LEFT, blanco, BORDER_ALL_EXCEPT_RIGHT));
            table.addCell(createContentCell(descuento, opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));
        }
        // Total
        PdfPCell totalLabelCell = createContentCell("Total:", openSans9SemiBold, Element.ALIGN_RIGHT, blanco, Rectangle.NO_BORDER);
        totalLabelCell.setColspan(colspan);
        table.addCell(totalLabelCell);
        PdfPCell totalValueCell = createContentCell(total, opnS9, Element.ALIGN_RIGHT, blanco, Rectangle.BOX);
        table.addCell(totalValueCell);
        return table;
    }

    /**
     * Genera la tabla que contiene los datos de los CFDI relacionados
     * @param cfdiRelacionados lista que contiene los datos de los CFDI relacionados
     * @return la tabla con la información de los CFDI relacionados
     */
    private PdfPTable createRelatedCfdiTable(List<Map<String, String>> cfdiRelacionados) {
        // #, UUID, Tipo de Relación
        PdfPTable table = new PdfPTable(new float[]{0.5f, 2.5f, 5.0f});
        table.setWidthPercentage(widthPtage);
        table.setSpacingAfter(5f);

        // Header
        table.addCell(createHeaderCell("#", grisAzuladoClaro));
        table.addCell(createHeaderCell("UUID", grisAzuladoClaro));
        table.addCell(createHeaderCell("Tipo de Relación", grisAzuladoClaro));

        // Rows
        if (cfdiRelacionados != null && !cfdiRelacionados.isEmpty()) {
            for (Map<String, String> cfdi : cfdiRelacionados) {
                table.addCell(createContentCell(cfdi.get("num"), opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                table.addCell(createContentCell(cfdi.get("uuidRelacionado"), opnS9, Element.ALIGN_LEFT, blanco, Rectangle.BOX));
                table.addCell(createContentCell(cfdi.get("tipoRelacion"), opnS9, Element.ALIGN_LEFT, blanco, Rectangle.BOX));
            }
            return table;
        }

        PdfPCell noRelatedCfdiCell = createContentCell("No hay CFDI relacionados", opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX);
        noRelatedCfdiCell.setColspan(3); // Spans all 3 columns
        table.addCell(noRelatedCfdiCell);
        return table;
    }

    /**
     * Genera la tabla que contiene los datos de los pagos realizados
     * @param pagosDocumentos lista que contiene los datos de los pagos realizados
     * @return la tabla con la información de los pagos
     */
    private PdfPTable createDetallesPagoTable(List<DoctoRelacionado> pagosDocumentos) {
        // #, UUID, Tipo de Relación
        PdfPTable table = new PdfPTable(new float[]{0.2f, 1.5f, 0.5f, 0.2f, 0.6f, 0.2f, 0.6f, 0.2f, 0.6f});
        table.setWidthPercentage(widthPtage);
        table.setSpacingAfter(5f);

        // Header
        table.addCell(createHeaderCell("#", grisAzuladoClaro));
        table.addCell(createHeaderCell("UUID", grisAzuladoClaro));
        table.addCell(createHeaderCell("Parcialidad", grisAzuladoClaro));
        table.addCell(createHeaderCell("", grisAzuladoClaro));
        table.addCell(createHeaderCell("Saldo Anterior", grisAzuladoClaro));
        table.addCell(createHeaderCell("", grisAzuladoClaro));
        table.addCell(createHeaderCell("Pago", grisAzuladoClaro));
        table.addCell(createHeaderCell("", grisAzuladoClaro));
        table.addCell(createHeaderCell("Saldo Insoluto", grisAzuladoClaro));

        // Rows
        if (pagosDocumentos != null && !pagosDocumentos.isEmpty()) {
            int i = 1;
            for (DoctoRelacionado docto : pagosDocumentos) {
                table.addCell(createContentCell(String.valueOf(i), opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX));
                table.addCell(createContentCell(docto.getIdDocumento(), opnS9, Element.ALIGN_LEFT, blanco, Rectangle.BOX));
                table.addCell(createContentCell(String.valueOf(docto.getNoParcialidad()), opnS9, Element.ALIGN_LEFT, blanco, Rectangle.BOX));
                table.addCell(createContentCell(" $", opnS9, Element.ALIGN_LEFT, blanco, BORDER_ALL_EXCEPT_RIGHT));
                table.addCell(createContentCell(Utilities.formatoPesos.format(docto.getSaldoAnterior()), opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));
                table.addCell(createContentCell(" $", opnS9, Element.ALIGN_LEFT, blanco, BORDER_ALL_EXCEPT_RIGHT));
                table.addCell(createContentCell(Utilities.formatoPesos.format(docto.getPago()), opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));
                table.addCell(createContentCell(" $", opnS9, Element.ALIGN_LEFT, blanco, BORDER_ALL_EXCEPT_RIGHT));
                table.addCell(createContentCell(Utilities.formatoPesos.format(docto.getSaldoInsoluto()), opnS9, Element.ALIGN_RIGHT, blanco, BORDER_ALL_EXCEPT_LEFT));
                i++;
            }
            return table;
        }
        PdfPCell noRelatedCfdiCell = createContentCell("No hay CFDI relacionados", opnS9, Element.ALIGN_CENTER, blanco, Rectangle.BOX);
        noRelatedCfdiCell.setColspan(3); // Spans all 3 columns
        table.addCell(noRelatedCfdiCell);
        return table;
    }

    // Métodos auxiliares para crear celdas de tabla
    private PdfPCell createHeaderCell(String text, BaseColor bgColor) {
        return createHeaderCell(text, bgColor, Element.ALIGN_CENTER);
    }

    private PdfPCell createHeaderCell(String text, BaseColor bgColor, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, opnS9N)); // Usar negrita para encabezados
        cell.setBackgroundColor(bgColor);
        cell.setHorizontalAlignment(align);
        if (text.isBlank()) cell.setBorder(BORDER_ALL_EXCEPT_RIGHT);
        if (montos.contains(text)) cell.setBorder(BORDER_ALL_EXCEPT_LEFT);
        return cell;
    }

    private PdfPCell createContentCell(String text, Font font, int align, BaseColor bgColor, int border) {
        PdfPCell cell;
        Phrase phrase = new Phrase();

        while (text.contains(CADENA_ABRIR_STRING) && text.contains(CADENA_CERRAR_STRING)) {
            int startIndex = text.indexOf(CADENA_ABRIR_STRING);
            int endIndex = text.indexOf(CADENA_CERRAR_STRING);
            if (endIndex <= startIndex) break;

            String normalText = text.substring(0, startIndex);
            phrase.add(new Chunk(normalText, font));

            String boldText = text.substring(startIndex + CADENA_ABRIR_STRING.length(), endIndex);
            Font boldFont = font.getBaseFont() != null
                    ? new Font(font.getBaseFont(), font.getSize(), Font.BOLD)
                    : font;
            phrase.add(new Chunk(boldText, boldFont));

            text = text.substring(endIndex + CADENA_CERRAR_STRING.length());
        }
        if (!text.isEmpty()) phrase.add(new Chunk(text, font));

        cell = new PdfPCell(phrase);
        cell.setBackgroundColor(bgColor);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorder(border);
        return cell;
    }

    /**
     * Crea una celda con texto que puede contener &lt;strong&gt;...&lt;/strong&gt; para negritas.
     * Usa la fuente negrita del documento (opnS9N) para que se vea correctamente en el PDF.
     */
    private PdfPCell createContentCellWithBold(String text, Font fontNormal, Font fontBold, int align, BaseColor bgColor, int border) {
        Phrase phrase = new Phrase();
        while (text.contains(CADENA_ABRIR_STRING) && text.contains(CADENA_CERRAR_STRING)) {
            int startIndex = text.indexOf(CADENA_ABRIR_STRING);
            int endIndex = text.indexOf(CADENA_CERRAR_STRING);
            if (endIndex <= startIndex) break;

            String normalText = text.substring(0, startIndex);
            phrase.add(new Chunk(normalText, fontNormal));

            String boldText = text.substring(startIndex + CADENA_ABRIR_STRING.length(), endIndex);
            phrase.add(new Chunk(boldText, fontBold));

            text = text.substring(endIndex + CADENA_CERRAR_STRING.length());
        }
        if (!text.isEmpty()) phrase.add(new Chunk(text, fontNormal));

        PdfPCell cell = new PdfPCell(phrase);
        cell.setBackgroundColor(bgColor);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorder(border);
        return cell;
    }

    public PdfPCell whiteCellsContent(String txt, Font font, int align, int rect, int colspan, BaseColor color) {
        PdfPCell contCWhite = new PdfPCell(new Paragraph(txt, font));
        contCWhite.setColspan(colspan);
        contCWhite.setBackgroundColor(color);
        contCWhite.setHorizontalAlignment(align);
        contCWhite.setRowspan(1);
        contCWhite.setBorder(rect);
        return contCWhite;
    }

    //Metodo auxiliar para combinar serie y folio
    public static String combinarSerieFolio(Object serie, Object folio) {
        String s = Objects.toString(serie, "").trim();
        String f = Objects.toString(folio, "").trim();
        return (!s.isEmpty() || !f.isEmpty()) ? (s + "-" + f).replaceAll("^-|-$|^-$", "") : "";
    }

    //Metodo auxiliar para obtener la forma de pago
    private String obtenerFormaDePago(CFDI datoCFDI) {
        // 1. Obtenemos el código ("01", "03", etc.)
        String codigoFormaPago = datoCFDI.getFormaPago();

        // 2. Validamos que no venga nulo o vacío
        if (codigoFormaPago != null && !codigoFormaPago.isEmpty()) {
            // 3. Llamamos directo (sin Integer.valueOf)
            return catalogoFormaPagoRepository.obtenerFormaPago(codigoFormaPago);
        }

        // Retorno por defecto si no hay dato
        return "";
    }

    //Metodo auxiliar para obtener el metodo de pago
    @NotNull
    private static String obtenerMetodoPago(CFDI datoCFDI) {
        String metodoPago = datoCFDI.getMetodoPago() != null ? datoCFDI.getMetodoPago() : "";

        if (metodoPago.equals("PUE")) {
            metodoPago = "PUE – Pago en una sola Exhibición";
        } else if (metodoPago.equals("PPD")) {
            metodoPago = "PPD – Pago en Parcialidades o diferido";
        }
        return metodoPago;
    }

    //Metodo auxiliar para obtener el uso CFDI
    private String obtenerUSOCFDI(CFDI cfdi) {
        String usoCfdi = cfdi.getReceptor() != null && cfdi.getReceptor().getUsoCFDI() != null ? cfdi.getReceptor().getUsoCFDI() : null;
        if (usoCfdi != null) {
            usoCfdi = catalogoUsoCFDIRepository.obtenerUsoCFDI(usoCfdi);
        } else {
            usoCfdi = "";
        }
        return usoCfdi;
    }

    /**
     * Metodo el cual obtiene el ID de un CFDI para obtener el archivo XML guardado en la BD,
     * leerlo y procesarlo para obtener las incidencias encontradas
     * @param idDetalleXML el id del xml del cual se va a generar va a conseguir las incidencias
     * @param periodo el periodo en el que se encuentran el archivo xml
     * @param ejercicio el ejercicio en el que se encuentran el archivo xml
     * @param tipoReporte el tipo de reporte a generar
     * @return un mapa con la informacion de las incidencias
     * @throws IOException tira una excepcion si no se puede leer el archivo o si no se puede generar el Map
     */
    public Map<String, Object> obtenerIncidenciasArchivosGuardados(Integer idDetalleXML, String periodo, String ejercicio, int tipoReporte) throws IOException {
        List<File> listaArchivosIncidencias = new ArrayList<>();
        List<String> nombreArchivos = new ArrayList<>();
        List<String> listaDeIncidencias = new ArrayList<>();
        Set<String> archivosUnicos = new HashSet<>();
        File archivo;
        List<Integer> idIncidencias = datosCFDIRepository.obtenerCFDIsConAdvertencia(idDetalleXML);

        for (Integer id : idIncidencias) {
            String nombreArchivoXML = archivoRepository.obtenerRutaArchivoPorDatoCFDIXML(id);
            if (nombreArchivoXML == null) throw new FileNotFoundException("No se encontro el archivo: " + id);
            archivo = new File(FilesPath.pathGenerator(nombreArchivoXML.replace("\\", "/")));
            listaArchivosIncidencias.add(archivo);
            nombreArchivos.add(nombreArchivoXML);
        }

        for (int i = 0; i < listaArchivosIncidencias.size(); i++) {
            String nombre = nombreArchivos.get(i).replace("\\", "/");
            nombre = nombre.replace(".xml", "");
            String[] nombrePartes = nombre.split("/");
            File file = listaArchivosIncidencias.get(i);
            SolicitudCrearBotDTO solicitud = new SolicitudCrearBotDTO(periodo, ejercicio, TenantContext.getCurrentRfc());
            CFDIProcesado procesado = cfdiServ.subirCFDI(convertirFileAInputStream(file), null, nombrePartes[10].replace(".xml", ""), solicitud, true);
            listaDeIncidencias.addAll(procesado.getMensajeError());
        }
        incidencias = new ArrayList<>();
        for (String mensaje : listaDeIncidencias) {
            Map<String, String> incidenciaPorArchivo = new HashMap<>();

            int startIndexArchivo = mensaje.toLowerCase().indexOf(CADENA_ABRIR_STRING) + 1;
            int endIndexArchivo = mensaje.toLowerCase().indexOf(CADENA_CERRAR_STRING);

            nombreArchivo = "N/A";
            if (endIndexArchivo != -1 && endIndexArchivo > startIndexArchivo) {
                nombreArchivo = mensaje.substring(startIndexArchivo + 7, endIndexArchivo);
            }

            archivosUnicos.add(nombreArchivo);
            incidenciaPorArchivo.put(CADENA_ARCHIVO, nombreArchivo);

            String incidencia = "";
            if (endIndexArchivo != -1 && endIndexArchivo + 8 < mensaje.length()) {
                incidencia = mensaje.substring(endIndexArchivo + 9).trim();
            }

            incidenciaPorArchivo.put(CADENA_INCIDENCIA, incidencia);
            incidencias.add(incidenciaPorArchivo);
        }
        if (tipoReporte != 1) {
            Map<String, Object> incidenciasMap = new HashMap<>();
            incidenciasMap.put(CADENA_INCIDENCIA, incidencias);
            incidenciasMap.put(CADENA_ARCHIVO, archivosUnicos);
            incidenciasMap.put(CADENA_EJERCICIO, ejercicio);
            incidenciasMap.put(CADENA_PERIODO, periodo);
            return incidenciasMap;
        }
        this.ejercicio = ejercicio;
        this.periodo = periodo;
        if (archivosUnicos.size() == 1) this.nombreArchivo = archivosUnicos.iterator().next();

        return Collections.emptyMap();
    }

    public List<String> formatearIncicencias(List<Map<String, Object>> incidenciasList){
        List<String> incidenciasString = new ArrayList<>();
        for(Map<String, Object> incidencias : incidenciasList){
            String mensaje = incidencias.get(CADENA_INCIDENCIA).toString();
            if(mensaje == null || mensaje.isEmpty()){
                continue;
            }
            if(mensaje.startsWith(", ")){
                mensaje = mensaje.replace(", ", "");
            }
            mensaje = Character.toUpperCase(mensaje.charAt(0)) + mensaje.substring(1);
            incidenciasString.add(mensaje);
        }
        return incidenciasString;
    }

    /**
     * Obtiene las incidencias de unicamente la fecha  seleccionada
     * @param periodoStr mes
     * @param ejercicioStr año
     * @return lista de incidencias
     */
    public Map<String, Object> obtenerIncidenciasEjercicioPeriodo(String periodoStr, String ejercicioStr) throws IOException {
        List<File> listaArchivosIncidencias = new ArrayList<>();
        List<String> nombreArchivos = new ArrayList<>();
        List<String> listaDeIncidencias = new ArrayList<>();
        Set<String> archivosUnicos = new HashSet<>();
        File archivo;

        Integer ejercicio = Integer.valueOf(ejercicioStr.trim());
        Integer periodo = Integer.valueOf(periodoStr.trim());

        List<Integer> idIncidencias = datosCFDIRepository.obtenerCFDIsConAdvertenciaPeriodoEjercicio(periodo, ejercicio);

        for (Integer id : idIncidencias) {
            String nombreArchivoXML = archivoRepository.obtenerRutaArchivoPorDatoCFDIXML(id);
            if (nombreArchivoXML == null) throw new FileNotFoundException("No se encontro el archivo: " + id);
            archivo = new File(FilesPath.pathGenerator(nombreArchivoXML.replace("\\", "/")));
            listaArchivosIncidencias.add(archivo);
            nombreArchivos.add(nombreArchivoXML);
        }

        for (int i = 0; i < listaArchivosIncidencias.size(); i++) {
            String nombre = nombreArchivos.get(i).replace("\\", "/");
            nombre = nombre.replace(".xml", "");
            String[] nombrePartes = nombre.split("/");
            File file = listaArchivosIncidencias.get(i);
            SolicitudCrearBotDTO solicitud = new SolicitudCrearBotDTO(periodoStr, ejercicioStr, TenantContext.getCurrentRfc());
            CFDIProcesado procesado = cfdiServ.subirCFDI(convertirFileAInputStream(file), null, nombrePartes[10].replace(".xml", ""), solicitud, true);
            if (!procesado.getMensajeError().isEmpty()){
                listaDeIncidencias.addAll(procesado.getMensajeError());
            }

        }

        List<Map<String, String>> listIncidencias = new ArrayList<>();
        for (String mensaje : listaDeIncidencias) {
            Map<String, String> incidenciaPorArchivo = new HashMap<>();

            int startIndexArchivo = mensaje.toLowerCase().indexOf(CADENA_ABRIR_STRING) + 1;
            int endIndexArchivo = mensaje.toLowerCase().indexOf(CADENA_CERRAR_STRING);

            nombreArchivo = "N/A";
            if (endIndexArchivo != -1 && endIndexArchivo > startIndexArchivo) {
                nombreArchivo = mensaje.substring(startIndexArchivo + 7, endIndexArchivo);
            }

            archivosUnicos.add(nombreArchivo);
            incidenciaPorArchivo.put(CADENA_ARCHIVO, nombreArchivo);

            String incidencia = "";
            if (endIndexArchivo != -1 && endIndexArchivo + 8 < mensaje.length()) {
                incidencia = mensaje.substring(endIndexArchivo + 9).trim();
            }

            incidenciaPorArchivo.put(CADENA_INCIDENCIA, incidencia);
            listIncidencias.add(incidenciaPorArchivo);
        }
        Map<String, Object> incidenciasMap = new HashMap<>();
        incidenciasMap.put(CADENA_EJERCICIO, ejercicio);
        incidenciasMap.put(CADENA_PERIODO, periodo);

        if (listIncidencias.isEmpty() && archivosUnicos.isEmpty()) {
            incidenciasMap.put(CADENA_INCIDENCIA, "Vacio");
            incidenciasMap.put(CADENA_ARCHIVO, "Vacio");
        }else {
            incidenciasMap.put(CADENA_INCIDENCIA, listIncidencias);
            incidenciasMap.put(CADENA_ARCHIVO, archivosUnicos);
        }
        return incidenciasMap;

    }




}