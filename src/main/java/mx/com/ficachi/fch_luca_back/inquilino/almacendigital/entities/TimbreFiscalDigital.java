package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;

import java.time.LocalDateTime;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TimbreFiscalDigital {

    @JacksonXmlProperty(isAttribute = true, localName = CADENA_UUID)
    private String uuid;

    @JacksonXmlProperty(isAttribute = true, localName = CADENA_FECHATIMBRADO)
    @JsonFormat(pattern = FECHA_ISO)
    private LocalDateTime fechaTimbrado;

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public void setFechaTimbrado(LocalDateTime fechaTimbrado) {
        this.fechaTimbrado = fechaTimbrado;
    }
}