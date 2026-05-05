package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.Complemento;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.Pago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.Totales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos.Conceptos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.Impuestos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.ImpuestosLocales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.Retencion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.Traslado;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
@JacksonXmlRootElement(localName = "Comprobante")
public class CFDI {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_VERSION)
    private String version;

    @JacksonXmlProperty(localName = CFDI_COMPLEMENTO)
    private Complemento complemento;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_TIPODECOMPROBANTE)
    private String tipoDeComprobante;

    @JacksonXmlProperty(isAttribute = true, localName = CADENA_CAPITAL_FECHA)
    @JsonFormat(pattern = FECHA_ISO)
    private Timestamp fecha;

    @JacksonXmlProperty(localName = CFDI_EMISOR)
    private RFC emisor;

    @JacksonXmlProperty(localName = CFDI_RECEPTOR)
    private RFC receptor;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = CFDI_CFDIRELACIONADOS)
    private List<CfdiRelacionados> cfdiRelacionados;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_FOLIO)
    private String folio;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_SERIE)
    private String serie;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_SUBTOTAL)
    private BigDecimal subTotal;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_MONEDA)
    private String moneda;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_FORMAPAGO)
    private String formaPago;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_TOTAL)
    private BigDecimal total;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_METODOPAGO)
    private String metodoPago;

    @JacksonXmlProperty(localName = CFDI_IMPUESTOS)
    private Impuestos impuestos;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DESCUENTO)
    private BigDecimal descuento;

    @JacksonXmlProperty(localName = CFDI_CONCEPTOS)
    private Conceptos concepto;

    @JacksonXmlProperty(isAttribute = true, localName = "LugarExpedicion")
    private Integer lugarExpedicion;

    @JacksonXmlProperty(isAttribute = true, localName = "TipoCambio")
    private BigDecimal tipoCambio;

    @JacksonXmlProperty( localName = "CondicionesDePago")
    private String condicionesDePago;

    @JacksonXmlProperty(isAttribute = true, localName = "Exportacion")
    private String exportacion;

    @JacksonXmlProperty(localName = "InformacionGlobal")
    private InformacionGlobal informacionGlobal;

    @JacksonXmlProperty(localName = "Addenda")
    private Object addenda;

    private Long idArchivo;

    private Long idUsuarioGeneral;
    @Override
    public String toString() {
        StringBuilder resultado = new StringBuilder();

        // Validación null-safe para UUID y Fecha Timbrado
        String uuid = (complemento != null && complemento.getTimbreFiscalDigital() != null)
                ? complemento.getTimbreFiscalDigital().getUuid() : "N/A";
        String fechaTimbrado = (complemento != null && complemento.getTimbreFiscalDigital() != null)
                ? complemento.getTimbreFiscalDigital().getFechaTimbrado().toString() : "N/A";

        resultado.append(String.format(
                """
                  CFDI {
                    Version = '%s',
                    Tipo de Comprobante = '%s',
                    UUID = '%s',
                    RFC Emisor = '%s',
                    Nombre Emisor = '%s',
                    RegimenFiscalEmisor = '%s',
                    RFC Receptor = '%s',
                    Nombre Receptor = '%s',
                    Uso CFDI = '%s',
                    Fecha de Timbrado = '%s',
                    Fecha Emisión = '%s',
                    Folio = '%s',
                    Serie = '%s',
                    Sub Total = '%s',
                    Moneda = '%s',
                    Forma de Pago = '%s',
                    Total = '%s',
                    Metodo de Pago = '%s',
                    Descuento = '%s',
                    Lugar de Expedición = '%s',
                    Tipo de Cambio = '%s',
                    Exportacion = '%s',
                """, version, tipoDeComprobante, uuid,
                emisor.getRfc(), emisor.getNombre(), emisor.getRegimen(), receptor.getRfc(), receptor.getNombre(),
                receptor.getUsoCFDI(), fechaTimbrado, fecha, folio, serie,
                subTotal, moneda, formaPago, total, metodoPago, descuento, lugarExpedicion, tipoCambio, exportacion
        ));

        appendCfdiRelacionados(resultado);
        appendConceptos(resultado);
        appendRelacionPagos(resultado); // <--- AQUI ESTÁ LA GRAN ACTUALIZACIÓN
        appendImpuestosLocales(resultado);
        appendImpuestos(resultado);

        resultado.append("\n}"); // Cierre final limpio
        return resultado.toString();
    }

    private void appendCfdiRelacionados(StringBuilder resultado) {
        if (cfdiRelacionados != null) {
            String relacionStr = """
                  {
                    Tipo Relación = '%s',
                    UUID = '%s'
                  },
                """;

            resultado.append("\n  RELACIONES [\n");
            cfdiRelacionados.forEach(relacion -> {
                String uuidRel = (relacion.getRelacionado() != null) ? relacion.getRelacionado().getUuid() : "N/A";
                resultado.append(String.format(relacionStr, relacion.getTipoRelacion(), uuidRel));
            });
            resultado.append("  ]");
        }
    }

    private void appendConceptos(StringBuilder resultado) {
        if(concepto != null && concepto.getValores() != null) {
            resultado.append("\n  CONCEPTO(S) [\n");

            final String formato = """
                                      {
                                        ClaveProdServ = '%s',
                                        Cantidad = '%s',
                                        ClaveUnidad = '%s',
                                        Descripción = '%s',
                                        ValorUnitario = '%s',
                                        Importe = '%s',
                                        Descuento = '%s',
                                        ObjetoImp = '%s', 
                                   """;
            // Agregué ObjetoImp que es vital en 4.0

            concepto.getValores().forEach(concp -> {
                resultado.append(String.format(formato,
                        concp.getClaveProdServ(), concp.getCantidad(), concp.getClaveUnidad(),
                        concp.getDescripcion(), concp.getValorUnitario(), concp.getSubTotal(),
                        concp.getDescuento() != null ? concp.getDescuento() : "0",
                        concp.getObjetoImp()
                ));

                // Impuestos a nivel concepto (anidado)
                if (concp.getImpuestos() != null) {
                    resultado.append("        ImpuestosConcepto {\n");
                    retenciones(resultado, concp.getImpuestos().getRetencion(), true);
                    trasladados(resultado, concp.getImpuestos().getTrasladado(), true);
                    resultado.append("        }\n");
                }
                resultado.append("      },\n"); // Cierre del concepto
            });
            resultado.append("  ]");
        }
    }

    /**
     * ACTUALIZADO PARA REP 2.0 (PAGOS)
     * Formato jerárquico completo: Totales -> Pagos -> Doctos Relacionados
     */
    private void appendRelacionPagos(StringBuilder resultado) {
        if (complemento != null && complemento.getPagos() != null) {
            resultado.append("\n  COMPLEMENTO PAGOS 2.0 [\n");

            // 1. TOTALES GLOBALES (Nivel Raíz del Complemento)
            Totales totales = complemento.getPagos().getTotales();
            if (totales != null) {
                resultado.append(String.format("""
                                      TOTALES GLOBALES {
                                        MontoTotalPagos = '%s',
                                        TotalRetencionesIVA = '%s',
                                        TotalRetencionesISR = '%s',
                                        TotalTrasladosBaseIVA16 = '%s',
                                        TotalTrasladosImpuestoIVA16 = '%s'
                                      },
                                    """,
                        totales.getMontoTotalPagos(),
                        totales.getTotalRetencionesIVA(), totales.getTotalRetencionesISR(),
                        totales.getTotalTrasladosBaseIVA16(), totales.getTotalTrasladosImpuestoIVA16()
                ));
            }

            // 2. LISTA DE PAGOS
            if (complemento.getPagos().getPago() != null) {

                String pagoStr = """
                          PAGO {
                            Fecha = '%s',
                            FormaPago = '%s',
                            MonedaP = '%s',
                            Monto = '%s',
                            TipoCambioP = '%s',
                            DOCTOS RELACIONADOS [
                        """;

                String doctoRelStr = """
                          {
                            UUID = '%s',
                            MonedaDR = '%s',
                            EquivalenciaDR = '%s',
                            NumParcialidad = '%s',
                            SaldoAnt = '%s',
                            Pagado = '%s',
                            SaldoInsoluto = '%s',
                            ObjetoImpDR = '%s'
                          },
                        """;

                complemento.getPagos().getPago().forEach(pago -> {
                    resultado.append(String.format(pagoStr,
                            pago.getFechaPago(), pago.getFormaDePagoP(),
                            pago.getMonedaP(), pago.getMonto(), pago.getTipoCambioP()
                    ));

                    // 3. DOCUMENTOS RELACIONADOS (Dentro de cada Pago)
                    if (pago.getDoctoRelacionado() != null) {
                        pago.getDoctoRelacionado().forEach(relacion ->
                                resultado.append(String.format(doctoRelStr,
                                        relacion.getIdDocumento(), relacion.getMonedaDR(),
                                        relacion.getEquivalenciaDR(), relacion.getNoParcialidad(),
                                        relacion.getSaldoAnterior(), relacion.getPago(),
                                        relacion.getSaldoInsoluto(), relacion.getObjetoImpDR()
                                )));
                    }
                    resultado.append("        ]\n"); // Cierre Doctos
                    resultado.append("      },\n");   // Cierre Pago Individual
                });
            }
            resultado.append("  ]"); // Cierre Complemento Pagos
        }
    }

    private void appendImpuestosLocales(StringBuilder resultado) {
        if(complemento != null && complemento.getImpuestosLocales() != null) {
            ImpuestosLocales impLoc = complemento.getImpuestosLocales();
            resultado.append("\n  IMPUESTOS LOCALES {\n");
            if (impLoc.getTotaldeRetenciones() != null)
                resultado.append("    TotalRetenidos = '")
                        .append(impLoc.getTotaldeRetenciones())
                        .append("',")
                        .append(System.lineSeparator());
            if (impLoc.getTotaldeTraslados() != null)
                resultado.append("    TotalTrasladados = '")
                        .append(impLoc.getTotaldeTraslados())
                        .append("',")
                        .append(System.lineSeparator());
            resultado.append("  }");
        }
    }

    private void appendImpuestos(StringBuilder resultado) {
        if (impuestos != null) {
            resultado.append("\n  IMPUESTOS GLOBALES {\n");

            if (impuestos.getTotalImpuestosRetenidos() != null)
                resultado.append("    TotalRetenidos = '")
                        .append(impuestos.getTotalImpuestosRetenidos())
                        .append("',")
                        .append(System.lineSeparator());
            if (impuestos.getTotalImpuestosTrasladados() != null)
                resultado.append("    TotalTrasladados = '")
                        .append(impuestos.getTotalImpuestosTrasladados())
                        .append("',")
                        .append(System.lineSeparator());

            retenciones(resultado, impuestos.getRetencion(), false);
            trasladados(resultado, impuestos.getTrasladado(), false);

            resultado.append("  }");
        }
    }

    // He ajustado ligeramente la indentación para que coincida con tu estilo jerárquico
    private void retenciones(StringBuilder resultado, Retencion reten, boolean isConceptLevel) {
        if (reten != null) {
            String indent = isConceptLevel ? "          " : "    "; // Más sangría si es concepto
            if(reten.getIsr() != null) resultado.append(indent).append(String.format("Ret_ISR = '%s',%n", reten.getIsr()));
            if(reten.getIva() != null) resultado.append(indent).append(String.format("Ret_IVA = '%s',%n", reten.getIva()));
            if(reten.getIeps() != null) resultado.append(indent).append(String.format("Ret_IEPS = '%s',%n", reten.getIeps()));
        }
    }

    private void trasladados(StringBuilder resultado, Traslado trasl, boolean isConceptLevel) {
        if (trasl != null) {
            String indent = isConceptLevel ? "          " : "    ";
            if(trasl.getIva() != null) resultado.append(indent).append(String.format("Tras_IVA = '%s',%n", trasl.getIva()));
            if(trasl.getIeps() != null) resultado.append(indent).append(String.format("Tras_IEPS = '%s',%n", trasl.getIeps()));
        }
    }
}