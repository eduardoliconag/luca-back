package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "paises" )
public class Pais {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_pais" )
    @JsonProperty("id_pais")
    private Long idPais;

    @NotNull
    @Column ( name = "nombre_pais" )
    @JsonProperty ( "nombre_pais")
    private String nombre;

    @NotNull
    @Column ( name = "ISO_alfa2" )
    @JsonProperty ( "ISO_alfa2")
    private String claveISODos;

    @NotNull
    @Column ( name = "ISO_numerico" )
    @JsonProperty ( "ISO_numerico")
    private String claveNumerica;

    @NotNull
    @Column ( name = "ISO_alfa3" )
    @JsonProperty ( "ISO_alfa3")
    private String claveISOTres;

    @NotNull
    @Column ( name = "codigo_pais" )
    @JsonProperty ( "codigo_pais")
    private String codigoPais;

    public Long getIdPais() {
        return idPais;
    }

    public void setIdPais(Long idPais) {
        this.idPais = idPais;
    }

    public String getCodigoPais() {
        return codigoPais;
    }

    public void setCodigoPais(String codigoPais) {
        this.codigoPais = codigoPais;
    }

    public String getClaveISOTres() {
        return claveISOTres;
    }

    public void setClaveISOTres(String claveISOTres) {
        this.claveISOTres = claveISOTres;
    }

    public String getClaveNumerica() {
        return claveNumerica;
    }

    public void setClaveNumerica(String claveNumerica) {
        this.claveNumerica = claveNumerica;
    }

    public String getClaveISODos() {
        return claveISODos;
    }

    public void setClaveISODos(String claveISODos) {
        this.claveISODos = claveISODos;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}