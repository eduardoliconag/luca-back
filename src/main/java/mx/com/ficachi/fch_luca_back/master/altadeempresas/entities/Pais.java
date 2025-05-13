package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Entity
@Table(name = "paises")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pais {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PAIS_ID)
    @JsonProperty(PAIS_ID)
    private Long idPais;

    @NotNull
    @Column(name = PAIS_NOMBRE)
    @JsonProperty(PAIS_NOMBRE)
    private String nombre;

    @NotNull
    @Column(name = PAIS_ISOALFA2)
    @JsonProperty(PAIS_ISOALFA2)
    private String claveISODos;

    @NotNull
    @Column(name = PAIS_ISONUMERICO)
    @JsonProperty(PAIS_ISONUMERICO)
    private String claveNumerica;

    @NotNull
    @Column(name = PAIS_ISOALFA3)
    @JsonProperty(PAIS_ISOALFA3)
    private String claveISOTres;

    @NotNull
    @Column(name = PAIS_CODIGO)
    @JsonProperty(PAIS_CODIGO)
    private String codigoPais;

    // Getters and Setters

    public Long getIdPais() {
        return idPais;
    }

    public void setIdPais(Long idPais) {
        this.idPais = idPais;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getClaveISODos() {
        return claveISODos;
    }

    public void setClaveISODos(String claveISODos) {
        this.claveISODos = claveISODos;
    }

    public String getClaveNumerica() {
        return claveNumerica;
    }

    public void setClaveNumerica(String claveNumerica) {
        this.claveNumerica = claveNumerica;
    }

    public String getClaveISOTres() {
        return claveISOTres;
    }

    public void setClaveISOTres(String claveISOTres) {
        this.claveISOTres = claveISOTres;
    }

    public String getCodigoPais() {
        return codigoPais;
    }

    public void setCodigoPais(String codigoPais) {
        this.codigoPais = codigoPais;
    }
}
