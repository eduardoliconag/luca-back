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
}