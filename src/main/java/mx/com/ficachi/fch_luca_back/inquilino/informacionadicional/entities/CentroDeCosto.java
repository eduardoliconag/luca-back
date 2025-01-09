package mx.com.ficachi.fch_luca_back.master.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "centros_de_costos")
public class CentroDeCosto {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_centro_de_costo" )
    @JsonProperty("id_centro_de_costo")
    private Long idCentroDeCosto;

    @Column ( name = "categoria_superior" )
    @JsonProperty ( "categoria_superior")
    private int categoriaSuperior;

    @Column ( name = "nombre" )
    @JsonProperty ( "nombre")
    private String nombre;

    @Column ( name = "nivel" )
    @JsonProperty ( "nivel")
    private int nivel;

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCategoriaSuperior() {
        return categoriaSuperior;
    }

    public void setCategoriaSuperior(int categoriaSuperior) {
        this.categoriaSuperior = categoriaSuperior;
    }

    public Long getIdCentroDeCosto() {
        return idCentroDeCosto;
    }

    public void setIdCentroDeCosto(Long idCentroDeCosto) {
        this.idCentroDeCosto = idCentroDeCosto;
    }
}