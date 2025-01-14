package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "bancos")
public class Banco {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_banco" )
    @JsonProperty("id_banco")
    private Long idBanco;

    @NotNull
    @Column ( name = "nombre_banco" )
    @JsonProperty ( "nombre_banco")
    private String nombreBanco;

    @NotNull
    @Column ( name = "razon_social" )
    @JsonProperty ( "razon_social")
    private String razonSocial;

    @NotNull
    @Column ( name = "clave" )
    @JsonProperty ( "clave")
    private Character clave;

    public Character getClave() {
        return clave;
    }

    public void setClave(Character clave) {
        this.clave = clave;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getNombreBanco() {
        return nombreBanco;
    }

    public void setNombreBanco(String nombreBanco) {
        this.nombreBanco = nombreBanco;
    }

    public Long getIdBanco() {
        return idBanco;
    }

    public void setIdBanco(Long idBanco) {
        this.idBanco = idBanco;
    }
}