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
@Table( name = "cuentas_bancarias")
public class CuentaBancaria {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = CUENTABANCARIA_ID)
    @JsonProperty(CUENTABANCARIA_ID)
    private Long idCuentaBancaria;

    @Column ( name = BANCO_ID )
    @JsonProperty ( BANCO_ID)
    private Long idBanco;

    @Column ( name = BANCOEMPRESA_ID )
    @JsonProperty ( BANCOEMPRESA_ID)
    private Long idBancoEmpresa;

    @NotNull
    @Column ( name = CUENTABANCARIA_ALIAS)
    @JsonProperty (CUENTABANCARIA_ALIAS)
    private String alias;

    @NotNull
    @Column ( name = CUENTABANCARIA_CUENTA)
    @JsonProperty (CUENTABANCARIA_CUENTA)
    private String cuenta;

}