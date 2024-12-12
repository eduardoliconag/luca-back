package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "acentamientos" )
public class Acentamiento {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_acentamiento" )
    @JsonProperty("id_acentamiento")
    private Long idAcentamiento;

    @Column ( name = "id_codigo_postal" )
    @JsonProperty ( "id_codigo_postal")
    private Long idCodigoPostal;

    @Column ( name = "id_municipio" )
    @JsonProperty ( "id_municipio")
    private Long idMunicipio;

    @NotNull
    @Column ( name = "nombre_acentamiento" )
    @JsonProperty ( "nombre_acentamiento")
    private String nombreAcentamiento;

    @Column ( name = "tipo_acentamiento" )
    @JsonProperty ( "tipoAcentamiento")
    private String tipoAcentamiento;

    @Column ( name = "id_estado" )
    @JsonProperty ( "id_estado")
    private Long idEstado;

    @Column ( name = "id_ciudad" )
    @JsonProperty ( "id_ciudad")
    private Long idCiudad;

    public Long getIdCiudad() {
        return idCiudad;
    }

    public void setIdCiudad(Long idCiudad) {
        this.idCiudad = idCiudad;
    }

    public Long getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Long idEstado) {
        this.idEstado = idEstado;
    }

    public String getTipoAcentamiento() {
        return tipoAcentamiento;
    }

    public void setTipoAcentamiento(String tipoAcentamiento) {
        this.tipoAcentamiento = tipoAcentamiento;
    }

    public String getNombreAcentamiento() {
        return nombreAcentamiento;
    }

    public void setNombreAcentamiento(String nombreAcentamiento) {
        this.nombreAcentamiento = nombreAcentamiento;
    }

    public Long getIdMunicipio() {
        return idMunicipio;
    }

    public void setIdMunicipio(Long idMunicipio) {
        this.idMunicipio = idMunicipio;
    }

    public Long getIdCodigoPostal() {
        return idCodigoPostal;
    }

    public void setIdCodigoPostal(Long idCodigoPostal) {
        this.idCodigoPostal = idCodigoPostal;
    }

    public Long getIdAcentamiento() {
        return idAcentamiento;
    }

    public void setIdAcentamiento(Long idAcentamiento) {
        this.idAcentamiento = idAcentamiento;
    }
}