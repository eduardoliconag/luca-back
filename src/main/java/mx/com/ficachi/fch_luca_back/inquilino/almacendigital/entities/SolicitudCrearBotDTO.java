package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_FIN;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_INICIO;

@Setter
@Getter
public class SolicitudCrearBotDTO {
    private String password;
    private String year;
    private String month;
    @JsonProperty(CADENA_INICIO)
    private String diaInicio;
    @JsonProperty(CADENA_FIN)
    private String diaFin;
    private String rfc;

    /**
     * Constructor para los datos basicos generales.
     * @param month Mes seleccionado.
     * @param year Año seleccionado.
     * @param rfc RFC del solicitante.
     */
    public SolicitudCrearBotDTO(String month, String year, String rfc) {
        this.month = month;
        this.year = year;
        this.rfc = rfc;
    }
}