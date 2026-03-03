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
@Table(name = "grupos_empresas")
@JsonIgnoreProperties(ignoreUnknown = true)
public class GrupoEmpresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = GRUPOEMPRESA_ID)
    @JsonProperty(GRUPOEMPRESA_ID)
    private Long idGrupoEmpresa;

    @Column(name = GRUPO_ID)
    @JsonProperty(GRUPO_ID)
    private Long idGrupo;

    @Column(name = EMPRESA_ID)
    @JsonProperty(GRUPOEMPRESA_IDEMPRESA)
    private Long idEmpresa;

}