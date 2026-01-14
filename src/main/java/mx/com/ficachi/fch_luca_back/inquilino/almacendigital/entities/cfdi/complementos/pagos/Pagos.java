package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.PAGOS_PAGO;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pagos {

    @JacksonXmlProperty(isAttribute = true, localName = "Version")
    private String version;

    @JacksonXmlProperty(localName = "Totales")
    private Totales totales;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = PAGOS_PAGO)
    private List<Pago> pago;

}