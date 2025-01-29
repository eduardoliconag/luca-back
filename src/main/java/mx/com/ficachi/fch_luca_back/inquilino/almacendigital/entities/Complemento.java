package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Complemento {

    @JacksonXmlProperty(localName = "TimbreFiscalDigital")
    private TimbreFiscalDigital timbreFiscalDigital;

    @JacksonXmlProperty(localName = "Pagos")
    private Pagos pagos;

    @JacksonXmlProperty(localName = "ImpuestosLocales")
    private ImpuestosLocales impuestosLocales;

    public TimbreFiscalDigital getTimbreFiscalDigital() {
        return timbreFiscalDigital;
    }

    public void setTimbreFiscalDigital(TimbreFiscalDigital timbreFiscalDigital) {
        this.timbreFiscalDigital = timbreFiscalDigital;
    }

    public Pagos getPagos() {
        return pagos;
    }

    public void setPagos(Pagos pagos) {
        this.pagos = pagos;
    }

    public ImpuestosLocales getImpuestosLocales() {
        return impuestosLocales;
    }

    public void setImpuestosLocales(ImpuestosLocales impuestosLocales) {
        this.impuestosLocales = impuestosLocales;
    }
}