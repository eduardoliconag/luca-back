package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "partes_relacionadas")
public class ParteRelacionada {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_parte_relacionada" )
    @JsonProperty("id_parte_relacionada")
    private Long idParteRelacionada;

    @NotNull
    @Column ( name = "tipo_persona" )
    @JsonProperty ( "tipo_persona")
    private String tipoPersona;

    @Column ( name = "nombre" )
    @JsonProperty ( "nombre")
    private String nombre;

    @Column ( name = "nombres" )
    @JsonProperty ( "nombres")
    private String nombres;

    @Column ( name = "primer_apellido" )
    @JsonProperty ( "primer_apellido")
    private String primerApellido;

    @Column ( name = "segundo_apellido" )
    @JsonProperty ( "segundo_apellido")
    private String segundoApellido;

    @Column ( name = "id_regimen_societario" )
    @JsonProperty ( "id_regimen_societario")
    private Long idRegimenSocietario;

    @Column ( name = "razon_social" )
    @JsonProperty ( "razon_social")
    private String razonSocial;

    @Column ( name = "rfc" )
    @JsonProperty ( "rfc")
    private String rfc;

    public Long getIdParteRelacionada() {
        return idParteRelacionada;
    }

    public void setIdParteRelacionada(Long idParteRelacionada) {
        this.idParteRelacionada = idParteRelacionada;
    }

    public Long getIdRegimenSocietario() {
        return idRegimenSocietario;
    }

    public void setIdRegimenSocietario(Long idRegimenSocietario) {
        this.idRegimenSocietario = idRegimenSocietario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getRfc() {
        return rfc;
    }

    public void setRfc(String rfc) {
        this.rfc = rfc;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getTipoPersona() {
        return tipoPersona;
    }

    public void setTipoPersona(String tipoPersona) {
        this.tipoPersona = tipoPersona;
    }
}