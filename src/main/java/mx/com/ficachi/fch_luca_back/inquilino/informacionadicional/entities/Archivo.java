package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "archivos")
public class  Archivo {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_archivo" )
    @JsonProperty("id_archivo")
    private Long idArchivo;

    @NotNull
    @Column ( name = "nombre" )
    @JsonProperty ( "nombre")
    private String nombre;

    @NotNull
    @Column ( name = "ruta" )
    @JsonProperty ( "ruta")
    private String ruta;

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(Long idArchivo) {
        this.idArchivo = idArchivo;
    }
}