package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Traslado {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "Traslado")
    private List<Impuesto> trasladados;

    private BigDecimal iva;

    private BigDecimal ieps;

    private BigDecimal total;

    public List<Impuesto> getTrasladados() {
        return trasladados;
    }

    public void setTrasladados(List<Impuesto> trasladados) {
        this.trasladados = trasladados;
    }

    /**
     * Método que se debera mandar a llamar en caso que se quiera asignar valores a los impuestos por separado y sumarlos.
     */
    private void calcularImpuestosSeparados(){
        if(total != null){
            return;
        }
        iva = BigDecimal.ZERO;
        ieps = BigDecimal.ZERO;

        for (Impuesto imp : trasladados) {
            switch (imp.getImpuesto()) {
                case "002": iva = iva.add(imp.getImporte()); break;
                case "003": ieps = ieps.add(imp.getImporte()); break;
            }
        }

        total = iva.add(ieps);
    }

    public BigDecimal getIeps() {
        calcularImpuestosSeparados();
        return ieps;
    }

    public BigDecimal getIva() {
        calcularImpuestosSeparados();
        return iva;
    }

    public BigDecimal getTotal() {
        calcularImpuestosSeparados();
        return total;
    }
}