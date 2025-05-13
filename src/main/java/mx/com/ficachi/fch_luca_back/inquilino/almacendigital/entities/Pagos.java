package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pagos {

    @JacksonXmlProperty(localName = "Pago")
    private Pago pago;

    public void setPago(Pago pago) {
        this.pago = pago;
    }
}