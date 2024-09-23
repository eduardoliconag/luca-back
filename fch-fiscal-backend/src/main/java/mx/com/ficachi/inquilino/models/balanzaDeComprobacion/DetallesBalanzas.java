package mx.com.ficachi.inquilino.models.balanzaDeComprobacion;

import jakarta.persistence.*;
import org.springframework.data.annotation.Immutable;

import java.math.BigDecimal;

@Entity
@Table(name ="detalles_balanzas")
@Immutable
public class DetallesBalanzas {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column (name ="id_detalle_balanza")
    private Long idDetalleBalanza;

    @Column (name = "id_balanza")
    private Integer idBalanza;

    @Column (name = "id_cuenta")
    private Integer idCuenta;

    @Column(name = "periodo_ejercicio")
    private Integer periodoEjercicio;

    @Column(name = "periodo_mes")
    private Integer periodoMes;

    @Column (name = "saldo_inicial")
    private BigDecimal saldoInicial;

    @Column (name = "cargo")
    private BigDecimal cargo;

    @Column (name = "abono")
    private BigDecimal abono;

    @Column (name = "saldo_final")
    private BigDecimal saldoFinal;

    @Transient
    private String noCuenta;

    public Long getIdDetalleBalanza() {
        return idDetalleBalanza;
    }

    public void setIdDetalleBalanza(Long idDetalleBalanza) {
        this.idDetalleBalanza = idDetalleBalanza;
    }

    public Integer getIdBalanza() {
        return idBalanza;
    }

    public void setIdBalanza(Integer idBalanza) {
        this.idBalanza = idBalanza;
    }

    public Integer getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(Integer idCuenta) {
        this.idCuenta = idCuenta;
    }

    public Integer getPeriodoEjercicio() {
        return periodoEjercicio;
    }

    public void setPeriodoEjercicio(Integer periodoEjercicio) {
        this.periodoEjercicio = periodoEjercicio;
    }

    public Integer getPeriodoMes() {
        return periodoMes;
    }

    public void setPeriodoMes(Integer periodoMes) {
        this.periodoMes = periodoMes;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public void setSaldoInicial(BigDecimal saldoInicial) {
        this.saldoInicial = saldoInicial;
    }

    public BigDecimal getCargo() {
        return cargo;
    }

    public void setCargo(BigDecimal cargo) {
        this.cargo = cargo;
    }

    public BigDecimal getAbono() {
        return abono;
    }

    public void setAbono(BigDecimal abono) {
        this.abono = abono;
    }

    public BigDecimal getSaldoFinal() {
        return saldoFinal;
    }

    public void setSaldoFinal(BigDecimal saldoFinal) {
        this.saldoFinal = saldoFinal;
    }

    public String getNoCuenta() {
        return noCuenta;
    }

    public void setNoCuenta(String noCuenta) {
        this.noCuenta = noCuenta;
    }
}
