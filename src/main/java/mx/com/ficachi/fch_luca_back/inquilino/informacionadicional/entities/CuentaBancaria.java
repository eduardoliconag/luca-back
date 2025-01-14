package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "cuentas_bancarias")
public class CuentaBancaria {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_cuenta_bancaria" )
    @JsonProperty("id_cuenta_bancaria")
    private Long idCuentaBancaria;

    @Column ( name = "id_banco" )
    @JsonProperty ( "id_banco")
    private Long idBanco;

    @Column ( name = "id_banco_empresa" )
    @JsonProperty ( "id_banco_empresa")
    private Long idBancoEmpresa;

    @NotNull
    @Column ( name = "alias" )
    @JsonProperty ( "alias")
    private String alias;

    @NotNull
    @Column ( name = "cuenta_bancaria" )
    @JsonProperty ( "cuenta_bancaria")
    private String cuenta;

    public Long getIdCuentaBancaria() {
        return idCuentaBancaria;
    }

    public void setIdCuentaBancaria(Long idCuentaBancaria) {
        this.idCuentaBancaria = idCuentaBancaria;
    }

    public Long getIdBancoEmpresa() {
        return idBancoEmpresa;
    }

    public void setIdBancoEmpresa(Long idBancoEmpresa) {
        this.idBancoEmpresa = idBancoEmpresa;
    }

    public Long getIdBanco() {
        return idBanco;
    }

    public void setIdBanco(Long idBanco) {
        this.idBanco = idBanco;
    }

    public String getCuenta() {
        return cuenta;
    }

    public void setCuenta(String cuenta) {
        this.cuenta = cuenta;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }
}