package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table( name = "fisica")
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties (ignoreUnknown = true)
public class Fisica {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    @Column( name = "id_fisica")
    @JsonProperty("id_fisica")

    private Long idFisica;

    @NotNull
    @Column ( name = "id_persona" )
    @JsonProperty ("id_persona" )
    private Long idPersona;

    @NotNull
    @Column ( name = "nombre" )
    private String nombre;

    @Column ( name = "nombres" )
    private String nombres;

    @NotNull
    @Column ( name = "primer_apellido" )
    @JsonProperty ( "primer_apellido")
    private String primerApellido;

    @Column ( name = "segundo_apellido" )
    @JsonProperty ("segundo_apellido")
    private String segundoApellido;

    Fisica(){}

    public Fisica(Long idPersona, String nombre, String nombres, String primerApellido, String segundoApellido) {
        this.idPersona = idPersona;
        this.nombre = nombre;
        this.nombres = nombres.isBlank() ? null : nombres;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido.isBlank() ? null : segundoApellido;
    }

    public Long getIdFisica() {
        return idFisica;
    }

    public void setIdFisica( Long idFisica) {
        this.idFisica = idFisica;
    }

    public @NotNull Long getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(@NotNull Long idPersona) {
        this.idPersona = idPersona;
    }

    public @NotNull String getNombre() {
        return nombre;
    }

    public void setNombre(@NotNull String nombre) {
        this.nombre = nombre;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public @NotNull String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(@NotNull String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }
}
