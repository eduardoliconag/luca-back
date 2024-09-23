package mx.com.ficachi.inquilino.models.catalogoDeCuentas;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Date;

@Entity
@Table(name = "cuentas")
@Immutable
public class Cuentas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuenta")
    private Integer idCuenta;

    @Column(name = "id_cuenta_acumuladora")
    private Integer idCuentaAcomuladora;

    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name="fecha_creacion")
    private Date fechaCreacion;

    @Column(name = "no_cuenta")
    private String noCuenta;

    @Column(name = "naturaleza")
    private String naturaleza;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "tipo_moneda")
    private String tipoMoneda;

    @Column(name = "estatus")
    private Integer estatus;

    @Column(name = "nivel")
    private Integer nivel;

    public Integer getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(Integer idCuenta) {
        this.idCuenta = idCuenta;
    }

    public Integer getIdCuentaAcomuladora() {
        return idCuentaAcomuladora;
    }

    public void setIdCuentaAcomuladora(Integer idCuentaAcomuladora) {
        this.idCuentaAcomuladora = idCuentaAcomuladora;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getNoCuenta() {
        return noCuenta;
    }

    public void setNoCuenta(String noCuenta) {
        this.noCuenta = noCuenta;
    }

    public String getNaturaleza() {
        return naturaleza;
    }

    public void setNaturaleza(String naturaleza) {
        this.naturaleza = naturaleza;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipoMoneda() {
        return tipoMoneda;
    }

    public void setTipoMoneda(String tipoMoneda) {
        this.tipoMoneda = tipoMoneda;
    }

    public Integer getEstatus() {
        return estatus;
    }

    public void setEstatus(Integer estatus) {
        this.estatus = estatus;
    }

    public Integer getNivel() {
        return nivel;
    }

    public void setNivel(Integer nivel) {
        this.nivel = nivel;
    }
}