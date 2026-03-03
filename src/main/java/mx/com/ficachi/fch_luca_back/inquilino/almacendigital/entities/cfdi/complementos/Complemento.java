package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.comercioexterior.ComercioExterior;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.Pagos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.TimbreFiscalDigital;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.ImpuestosLocales;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Complemento {

    @JacksonXmlProperty(localName = CFDI_TIMBREFISCALDIGITAL)
    private TimbreFiscalDigital timbreFiscalDigital;

    @JacksonXmlProperty(localName = CFDI_PAGOS)
    private Pagos pagos;

    @JacksonXmlProperty(localName = CFDI_IMPUESTOSLOCALES)
    private ImpuestosLocales impuestosLocales;

    @JacksonXmlProperty(localName = "ComercioExterior")
    private ComercioExterior comercioExterior;

}