package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name = "usuarios_empresas")
@JsonIgnoreProperties (ignoreUnknown = true)
public class UsuarioEmpresa {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column ( name = USUARIOEMPRESA_ID )
    @JsonProperty ( USUARIOEMPRESA_ID)
    private Long idUsuarioEmpresa;

    @NotNull
    @Column ( name = USUARIOGENERAL_ID )
    @JsonProperty ( USUARIOGENERAL_ID)
    private Long idUsuarioGeneral;

    @NotNull
    @Column ( name = EMPRESA_ID )
    @JsonProperty ( EMPRESA_ID)
    private Long idEmpresa;

    @Column ( name = KEY_ESTATUS)
    private int estatus = 1;

}