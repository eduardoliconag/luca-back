package mx.com.ficachi.master.tiposDeDomicilio.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "domicilios")
public class Domicilios {
    
    @Id
    private Long idDomicilio;

    @Column
    private int idTipoDomicilio;

    @Column
    private int idPersona;

    @Column
    private int idAsentamiento;

    @Column
    private String pais;

    @Column
    private String codigoPostal;

    @Column
    private String calle;

    @Column
    private String noExterior;

    @Column
    private String noInterior;

    @Column
    private String entre;

    @Column
    private String coloniaFraccionamiento;

    @Column
    private String ciudadPoblacionComunidad;

    @Column
    private String municipioDelegacion;

    @Column
    private String estado;
    
    @Column
    private String referencia;

    public Long getIdDomicilio() {
        return idDomicilio;
    }

    public void setIdDomicilio(Long idDomicilio) {
        this.idDomicilio = idDomicilio;
    }

    public int getIdTipoDomicilio() {
        return idTipoDomicilio;
    }

    public void setIdTipoDomicilio(int idTipoDomicilio) {
        this.idTipoDomicilio = idTipoDomicilio;
    }

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public int getIdAsentamiento() {
        return idAsentamiento;
    }

    public void setIdAsentamiento(int idAsentamiento) {
        this.idAsentamiento = idAsentamiento;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNoExterior() {
        return noExterior;
    }

    public void setNoExterior(String noExterior) {
        this.noExterior = noExterior;
    }

    public String getNoInterior() {
        return noInterior;
    }

    public void setNoInterior(String noInterior) {
        this.noInterior = noInterior;
    }

    public String getEntre() {
        return entre;
    }

    public void setEntre(String entre) {
        this.entre = entre;
    }

    public String getColoniaFraccionamiento() {
        return coloniaFraccionamiento;
    }

    public void setColoniaFraccionamiento(String coloniaFraccionamiento) {
        this.coloniaFraccionamiento = coloniaFraccionamiento;
    }

    public String getCiudadPoblacionComunidad() {
        return ciudadPoblacionComunidad;
    }

    public void setCiudadPoblacionComunidad(String ciudadPoblacionComunidad) {
        this.ciudadPoblacionComunidad = ciudadPoblacionComunidad;
    }

    public String getMunicipioDelegacion() {
        return municipioDelegacion;
    }

    public void setMunicipioDelegacion(String municipioDelegacion) {
        this.municipioDelegacion = municipioDelegacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }
}
