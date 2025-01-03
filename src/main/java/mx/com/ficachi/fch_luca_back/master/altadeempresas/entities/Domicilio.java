package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "domicilios" )
public class Domicilio {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_domicilio" )
    @JsonProperty("id_domicilio")
    private Long idDomicilio;

    @NotNull
    @Column ( name = "id_empresa" )
    @JsonProperty ( "id_empresa")
    private String idEmpresa;

    @NotNull
    @Column ( name = "calle" )
    @JsonProperty ( "calle")
    private String calle;

    @NotNull
    @Column ( name = "no_exterior" )
    @JsonProperty ( "no_exterior")
    private String noExterior;

    @Column ( name = "no_interior" )
    @JsonProperty ( "no_interior")
    private String noInterior;

    @Column ( name = "entre_entre" )
    @JsonProperty ( "entre_entre")
    private String entreEntre;

    @NotNull
    @Column ( name = "colonia_fraccionamiento" )
    @JsonProperty ( "colonia_fraccionamiento")
    private String coloniaFraccionamiento;

    @NotNull
    @Column ( name = "cp" )
    @JsonProperty ( "cp")
    private String cp;

    @NotNull
    @Column ( name = "ciudad_poblacion_comunidad" )
    @JsonProperty ( "ciudad_poblacion_comunidad")
    private String ciudadPoblacionComunidad;

    @NotNull
    @Column ( name = "municipio_delegacion" )
    @JsonProperty ( "municipio_delegacion")
    private String municipioDelegacion;

    @NotNull
    @Column ( name = "estado" )
    @JsonProperty ( "estado")
    private String estado;

    @NotNull
    @Column ( name = "pais" )
    @JsonProperty ( "pais")
    private String pais;

    @Column ( name = "referencia" )
    @JsonProperty ( "referencia")
    private String referencia;

    public Domicilio(){}

    public Domicilio(String pais, String cp, String estado, String municipioDelegacion, String ciudadPoblacionComunidad,
                     String coloniaFraccionamiento, String calle, String noExterior, String noInterior,
                     String entreEntre, String referencia){
        this.pais = pais;
        this.cp = cp;
        this.estado = estado;
        this.municipioDelegacion = municipioDelegacion;
        this.ciudadPoblacionComunidad = ciudadPoblacionComunidad;
        this.coloniaFraccionamiento = coloniaFraccionamiento;
        this.calle = calle;
        this.noExterior = noExterior;
        this.noInterior = noInterior.isBlank() ? null : noInterior;
        this.entreEntre = entreEntre.isBlank() ? null : entreEntre;
        this.referencia = referencia.isBlank() ? null : referencia;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMunicipioDelegacion() {
        return municipioDelegacion;
    }

    public void setMunicipioDelegacion(String municipioDelegacion) {
        this.municipioDelegacion = municipioDelegacion;
    }

    public String getCiudadPoblacionComunidad() {
        return ciudadPoblacionComunidad;
    }

    public void setCiudadPoblacionComunidad(String ciudadPoblacionComunidad) {
        this.ciudadPoblacionComunidad = ciudadPoblacionComunidad;
    }

    public String getCp() {
        return cp;
    }

    public void setCp(String cp) {
        this.cp = cp;
    }

    public String getColoniaFraccionamiento() {
        return coloniaFraccionamiento;
    }

    public void setColoniaFraccionamiento(String coloniaFraccionamiento) {
        this.coloniaFraccionamiento = coloniaFraccionamiento;
    }

    public String getEntreEntre() {
        return entreEntre;
    }

    public void setEntreEntre(String entreEntre) {
        this.entreEntre = entreEntre;
    }

    public String getNoInterior() {
        return noInterior;
    }

    public void setNoInterior(String noInterior) {
        this.noInterior = noInterior;
    }

    public String getNoExterior() {
        return noExterior;
    }

    public void setNoExterior(String noExterior) {
        this.noExterior = noExterior;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(String idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public Long getIdDomicilio() {
        return idDomicilio;
    }

    public void setIdDomicilio(Long idDomicilio) {
        this.idDomicilio = idDomicilio;
    }
}