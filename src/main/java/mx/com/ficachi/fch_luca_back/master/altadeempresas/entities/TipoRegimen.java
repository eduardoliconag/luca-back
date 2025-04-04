package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name = "tipos_regimenes")
@JsonIgnoreProperties(ignoreUnknown = true)
public class TipoRegimen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = TIPOREGIMEN_ID)
    @JsonProperty(TIPOREGIMEN_ID)
    private Long idTipoRegimen;

    @Column(name = TIPOREGIMEN_REGIMENFISCAL)
    @JsonProperty(TIPOREGIMEN_REGIMENFISCAL)
    private String regimenFiscal;

    @Column(name = TIPOREGIMEN_NOMBRETIPO)
    @JsonProperty(TIPOREGIMEN_NOMBRETIPO)
    private String nombreTipo;

    @Column(name = TIPOREGIMEN_TIPO)
    private int tipo;

    @Column(name = KEY_ESTATUS)
    private int estatus = 1;

}