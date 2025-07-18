package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Getter;
import lombok.Setter;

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

    private Long idArchivo;

    private Long idUsuarioGeneral;

    @Override
    public String toString() {
        StringBuilder resultado = new StringBuilder();
        resultado.append(String.format(
                """
                  CFDI{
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
                """, version, tipoDeComprobante, complemento.getTimbreFiscalDigital().getUuid(),
                emisor.getRfc(), emisor.getNombre(), emisor.getRegimen(), receptor.getRfc(), receptor.getNombre(),
                receptor.getUsoCFDI(), complemento.getTimbreFiscalDigital().getFechaTimbrado(), fecha, folio, serie,
                subTotal, moneda, formaPago, total, metodoPago, descuento, lugarExpedicion, tipoCambio
        ));

        appendCfdiRelacionados(resultado);
        appendConceptos(resultado);
        appendRelacionPagos(resultado);
        appendImpuestosLocales(resultado);
        appendImpuestos(resultado);

        resultado.append("}");
        return resultado.toString();
    }

    /**
     * En caso que existan CFDI relacionados se imprimen con el siguiente formato.
     *    RELACIONES [
     *       Tipo Relación = ''
     *       UUID = ''
     *    ]
     */
    private void appendCfdiRelacionados(StringBuilder resultado) {
        if (cfdiRelacionados != null) {
            resultado.append("""
                              RELACIONES [
                             """);
            cfdiRelacionados.forEach(relacion ->
                    resultado.append(String.format("""   
                                                        Tipo Relación = '%s',
                                                        UUID = '%s'
                                                    """, relacion.getTipoRelacion(),
                                                            relacion.getRelacionado().getUuid())));
            resultado.append("""   
                                ]
                              """);
        }
    }

    /**
     * Se imprimen los conceptos con el siguiente formato.
     *    CONCEPTO(S) [
     *       Descripción = ''
     *       ClaveUnidad = ''
     *       ClaveProdServ = ''
     *       Cantidad = ''
     *       ValorUnitario = ''
     *       SubTotal = ''
     *       Descuento = ''
     *       Total = ''
     *    ]
     */
    private void appendConceptos(StringBuilder resultado) {
        resultado.append("""
                           CONCEPTO(S) [
                          """);
        final String formato = """
                                Descripción = '%s',
                                ClaveUnidad = '%s',
                                ClaveProdServ = '%s',
                                Cantidad = '%s',
                                ValorUnitario = '%s',
                                SubTotal = '%s',
                               """;
        concepto.getValores().forEach(concp -> {

            resultado.append(String.format(formato,
                    concp.getDescripcion(), concp.getClaveUnidad(), concp.getClaveProdServ(),
                    concp.getCantidad(), concp.getValorUnitario(), concp.getSubTotal()
            ));

            if (concp.getDescuento() != null) {
                resultado.append(String.format("""
                                                Descuento = '%s'
                                               """, concp.getDescuento()));
            }

            if (concp.getImpuestos() != null) {
                retenciones(resultado, concp.getImpuestos().getRetencion(), true);
                trasladados(resultado, concp.getImpuestos().getTrasladado(), true);
            }

            resultado.append(String.format("""
                                             Total = '%s'
                                           """, concp.getTotal()));
        });
        resultado.append("""
                            ]
                         """);
    }

    /**
     * Cuando se tiene un CFDI de tipo 'P' y cuenta con relaciones entonces se imprimen de la siguiente manera.
     *    RELACIONES PAGOS [
     *       Tipo Relación = 'P01'
     *       UUID = ''
     *    ]
     */
    private void appendRelacionPagos(StringBuilder resultado) {
        if (complemento.getPagos() != null) {
            resultado.append("""   
                                RELACIONES PAGOS [
                             """);
            for(Pago pago : complemento.getPagos().getPago()){
                pago.getDoctoRelacionado().forEach(relacion ->
                        resultado.append(String.format("""
                                                        Tipo Relación = 'P01',
                                                        UUID = '%s'
                                                    """, relacion.getIdDocumento())));
            }
            resultado.append("""
                              ]
                             """);
        }
    }

    /**
     * Cuando se cuenta con impuestos Locales se imprimen de la siguiente manera.
     *    TotalImpuestosLocalesRetenidos = ''
     *    TotalImpuestosLocalesTrasladados = ''
     */
    private void appendImpuestosLocales(StringBuilder resultado) {
        ImpuestosLocales impLoc = complemento.getImpuestosLocales();
        if (impLoc != null) {
            if (impLoc.getTotaldeRetenciones() != null) {
                resultado.append(String.format("""
                                                TotalImpuestosLocalesRetenidos = '%s'
                                               """, impLoc.getTotaldeRetenciones()));
            }
            if (impLoc.getTotaldeTraslados() != null) {
                resultado.append(String.format("""
                                                TotalImpuestosLocalesTrasladados = '%s'
                                               """, impLoc.getTotaldeTraslados()));
            }
        }
    }

    /**
     * En caso que existan impuestos se manda a llamar, el cual se hará cargo de imprimirlos dependiendo si
     *  son por traslado o retención.
     */
    private void appendImpuestos(StringBuilder resultado) {
        if (impuestos != null) {
            retenciones(resultado, impuestos.getRetencion(), false);
            trasladados(resultado, impuestos.getTrasladado(), false);
        }
    }

    /**
     * Imprime las retenciones que se encuentren y en caso que sea llamado a nivel de concepto devolvera la suma de las
     *   mismas.
     *   TotalImpuestosRetenidos = ''
     *       ImpuestosRetenidosISR = ''
     *       ImpuestosRetenidosIVA = ''
     *       ImpuestosRetenidosIEPS = ''
      */
    private void retenciones(StringBuilder resultado, Retencion reten, boolean isConceptLevel) {

        if (reten != null) {

            if (!isConceptLevel) {
                resultado.append(String.format("""
                                                TotalImpuestosRetenidos = '%s'
                                               """, impuestos.getTotalImpuestosRetenidos()));
            }

            resultado.append(String.format("""
                                            ImpuestosRetenidosISR = '%s',
                                            ImpuestosRetenidosIVA = '%s',
                                            ImpuestosRetenidosIEPS = '%s'
                                           """, reten.getIsr(), reten.getIva(), reten.getIeps()
            ));
        }
    }

    /**
     * Imprime los trasladados que se encuentren y en caso que sea llamado a nivel de concepto devolvera la suma de los
     *   mismos.
     *   TotalImpuestosTrasladados = ''
     *       ImpuestosTrasladadosIVA = ''
     *       ImpuestosTrasladadosIEPS = ''
     */
    private void trasladados(StringBuilder resultado, Traslado trasl, boolean isConceptLevel) {

        if (trasl != null) {

            if (!isConceptLevel) {
                resultado.append(String.format("""
                                                TotalImpuestosTrasladados = '%s'
                                               """, impuestos.getTotalImpuestosTrasladados()));
            }

            resultado.append(String.format("""
                                            ImpuestosTrasladadosIVA = '%s',
                                            ImpuestosTrasladadosIEPS = '%s'
                                           """, trasl.getIva(), trasl.getIeps()
            ));
        }
    }

}