package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonInclude;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties (ignoreUnknown = true)
@Table ( name = "personas" )
public class Persona {

    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_persona" )
    @JsonProperty ("id_persona")
    private Long idPersona;

    @NotNull
    @Column ( name = "tipo" )
    @JsonProperty ( "tipo_persona")
    private String tipo;

    @NotNull
    @Column ( name = "rfc" )
    private String rfc;

    @Column ( name = "nombre_comercial" )
    @JsonProperty ( "nombre_comercial")
    private String nombreComercial=null;

    @NotNull
    @Column ( name = "estatus" )
    @JsonProperty ( "estatus_persona")
    private Integer estatus=1;

    public Persona(){
    }
    public Persona( String tipo, String rfc, String nombreComercial, Integer estatus ) {
        this.tipo = tipo;
        this.rfc = rfc;
        this.nombreComercial = nombreComercial.isBlank() ? null : nombreComercial;
        this.estatus = estatus;
    }

    public  Long getIdPersona() {
        return idPersona;
    }

    public void setIdPersona( Long idPersona) {
        this.idPersona = idPersona;
    }

    public @NotNull String getTipo() {
        return tipo;
    }

    public void setTipo(@NotNull String tipo) {
        this.tipo = tipo;
    }

    public @NotNull String getRfc() {
        return rfc;
    }

    public void setRfc(@NotNull String rfc) {
        this.rfc = rfc;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }

    public @NotNull Integer getEstatus() {
        return estatus;
    }

    public void setEstatus(@NotNull Integer estatus) {
        this.estatus = estatus;
    }
}
