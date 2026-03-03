package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "bancos_empresa")
public class BancoEmpresa {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = BANCOEMPRESA_ID )
    @JsonProperty(BANCOEMPRESA_ID)
    private Long idBancoEmpresa;

    @NotNull
    @Column ( name = CADENA_NOMBRE)
    @JsonProperty (CADENA_NOMBRE)
    private String nombre;

    @Column ( name = MORAL_RAZONSOCIAL )
    @JsonProperty ( MORAL_RAZONSOCIAL)
    private String razonSocial;

}