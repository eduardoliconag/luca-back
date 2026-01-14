package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Retencion {

    @Setter
    @Getter
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "Retencion")
    private List<Impuesto> retenciones;

    private BigDecimal isr;

    private BigDecimal iva;

    private BigDecimal ieps;

    private BigDecimal total;

    /**
     * Se debe mandar a llamar en caso que se quiera asignar valores a los impuestos por separado y sumarlos.
     */
    private void calcularImpuestosSeparados(){
        if(total != null){
            return;
        }
        isr = BigDecimal.ZERO;
        iva = BigDecimal.ZERO;
        ieps = BigDecimal.ZERO;

        for (Impuesto imp : retenciones) {
            switch (imp.getImpuesto()) {
                // Revisar po que no estamos usando un if/else o como minimo agregar un default.
                case "001": isr = isr.add(imp.getImporteSeguro()); break;
                case "002": iva = iva.add(imp.getImporteSeguro()); break;
                case "003": ieps = ieps.add(imp.getImporteSeguro()); break;
                default: break;
            }

        }

        total = isr.add(iva).add(ieps);

    }

    public BigDecimal getIva() {
        calcularImpuestosSeparados();
        return iva;
    }

    public BigDecimal getIsr() {
        calcularImpuestosSeparados();
        return isr;
    }

    public BigDecimal getIeps() {
        calcularImpuestosSeparados();
        return ieps;
    }

    public BigDecimal getTotal() {
        calcularImpuestosSeparados();
        return total;
    }
}