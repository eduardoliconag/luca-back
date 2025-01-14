package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "bancos_empresa")
public class BancoEmpresa {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_banco_empresa" )
    @JsonProperty("id_banco_empresa")
    private Long idBancoEmpresa;

    @NotNull
    @Column ( name = "nombre" )
    @JsonProperty ( "nombre")
    private String nombre;

    @Column ( name = "razon_social" )
    @JsonProperty ( "razon_social")
    private String razonSocial;

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getIdBancoEmpresa() {
        return idBancoEmpresa;
    }

    public void setIdBancoEmpresa(Long idBancoEmpresa) {
        this.idBancoEmpresa = idBancoEmpresa;
    }
}