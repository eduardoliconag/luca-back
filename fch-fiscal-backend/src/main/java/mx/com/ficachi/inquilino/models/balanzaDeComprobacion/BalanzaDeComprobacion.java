package mx.com.ficachi.inquilino.models.balanzaDeComprobacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Entity
@Table(name = "balanza_de_comprobacion")
@Immutable
public class BalanzaDeComprobacion {

    @Id
    @Column(name ="id_cuenta")
    private Integer idCuenta;

    @Column(name = "cuenta")
    private String noCuenta;

    @Column(name="descripcion")
    private String descripcion;

    @Column(name = "saldo_inicial_enero")
    private BigDecimal saldoInicialEnero;

    @Column(name = "cargo_enero")
    private BigDecimal cargoEnero;

    @Column(name = "abono_enero")
    private BigDecimal abonoEnero;

    @Column(name = "saldo_final_enero")
    private BigDecimal saldoFinalEnero;

    @Column(name = "saldo_inicial_febrero")
    private BigDecimal saldoInicialFebrero;

    @Column(name = "cargo_febrero")
    private BigDecimal cargoFebrero;

    @Column(name = "abono_febrero")
    private BigDecimal abonoFebrero;

    @Column(name = "saldo_final_febrero")
    private BigDecimal saldoFinalFebrero;

    @Column(name = "saldo_inicial_marzo")
    private BigDecimal saldoInicialMarzo;

    @Column(name = "cargo_marzo")
    private BigDecimal cargoMarzo;

    @Column(name = "abono_marzo")
    private BigDecimal abonoMarzo;

    @Column(name = "saldo_final_marzo")
    private BigDecimal saldoFinalMarzo;

    @Column(name = "saldo_inicial_abril")
    private BigDecimal saldoInicialAbril;

    @Column(name = "cargo_abril")
    private BigDecimal cargoAbril;

    @Column(name = "abono_abril")
    private BigDecimal abonoAbril;

    @Column(name = "saldo_final_abril")
    private BigDecimal saldoFinalAbril;

    @Column(name = "saldo_inicial_mayo")
    private BigDecimal saldoInicialMayo;

    @Column(name = "cargo_mayo")
    private BigDecimal cargoMayo;

    @Column(name = "abono_mayo")
    private BigDecimal abonoMayo;

    @Column(name = "saldo_final_mayo")
    private BigDecimal saldoFinalMayo;

    @Column(name = "saldo_inicial_junio")
    private BigDecimal saldoInicialJunio;

    @Column(name = "cargo_junio")
    private BigDecimal cargoJunio;

    @Column(name = "abono_junio")
    private BigDecimal abonoJunio;

    @Column(name = "saldo_final_junio")
    private BigDecimal saldoFinalJunio;

    @Column(name = "saldo_inicial_julio")
    private BigDecimal saldoInicialJulio;

    @Column(name = "cargo_julio")
    private BigDecimal cargoJulio;

    @Column(name = "abono_julio")
    private BigDecimal abonoJulio;

    @Column(name = "saldo_final_julio")
    private BigDecimal saldoFinalJulio;

    @Column(name = "saldo_inicial_agosto")
    private BigDecimal saldoInicialAgosto;

    @Column(name = "cargo_agosto")
    private BigDecimal cargoAgosto;

    @Column(name = "abono_agosto")
    private BigDecimal abonoAgosto;

    @Column(name = "saldo_final_agosto")
    private BigDecimal saldoFinalAgosto;

    @Column(name = "saldo_inicial_septiembre")
    private BigDecimal saldoInicialSeptiembre;

    @Column(name = "cargo_septiembre")
    private BigDecimal cargoSeptiembre;

    @Column(name = "abono_septiembre")
    private BigDecimal abonoSeptiembre;

    @Column(name = "saldo_final_septiembre")
    private BigDecimal saldoFinalSeptiembre;

    @Column(name = "saldo_inicial_octubre")
    private BigDecimal saldoInicialOctubre;

    @Column(name = "cargo_octubre")
    private BigDecimal cargoOctubre;

    @Column(name = "abono_octubre")
    private BigDecimal abonoOctubre;

    @Column(name = "saldo_final_octubre")
    private BigDecimal saldoFinalOctubre;

    @Column(name = "saldo_inicial_noviembre")
    private BigDecimal saldoInicialNoviembre;

    @Column(name = "cargo_noviembre")
    private BigDecimal cargoNoviembre;

    @Column(name = "abono_noviembre")
    private BigDecimal abonoNoviembre;

    @Column(name = "saldo_final_noviembre")
    private BigDecimal saldoFinalNoviembre;

    @Column(name = "saldo_inicial_diciembre")
    private BigDecimal saldoInicialDiciembre;

    @Column(name = "cargo_diciembre")
    private BigDecimal cargoDiciembre;

    @Column(name = "abono_diciembre")
    private BigDecimal abonoDiciembre;

    @Column(name = "saldo_final_diciembre")
    private BigDecimal saldoFinalDiciembre;

    public Integer getIdCuenta() {
        return idCuenta;
    }

    public String getNoCuenta() {
        return noCuenta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getSaldoInicialEnero() {
        return saldoInicialEnero;
    }

    public BigDecimal getCargoEnero() {
        return cargoEnero;
    }

    public BigDecimal getAbonoEnero() {
        return abonoEnero;
    }

    public BigDecimal getSaldoFinalEnero() {
        return saldoFinalEnero;
    }

    public BigDecimal getSaldoInicialFebrero() {
        return saldoInicialFebrero;
    }

    public BigDecimal getCargoFebrero() {
        return cargoFebrero;
    }

    public BigDecimal getAbonoFebrero() {
        return abonoFebrero;
    }

    public BigDecimal getSaldoFinalFebrero() {
        return saldoFinalFebrero;
    }

    public BigDecimal getSaldoInicialMarzo() {
        return saldoInicialMarzo;
    }

    public BigDecimal getCargoMarzo() {
        return cargoMarzo;
    }

    public BigDecimal getAbonoMarzo() {
        return abonoMarzo;
    }

    public BigDecimal getSaldoFinalMarzo() {
        return saldoFinalMarzo;
    }

    public BigDecimal getSaldoInicialAbril() {
        return saldoInicialAbril;
    }

    public BigDecimal getCargoAbril() {
        return cargoAbril;
    }

    public BigDecimal getAbonoAbril() {
        return abonoAbril;
    }

    public BigDecimal getSaldoFinalAbril() {
        return saldoFinalAbril;
    }

    public BigDecimal getSaldoInicialMayo() {
        return saldoInicialMayo;
    }

    public BigDecimal getCargoMayo() {
        return cargoMayo;
    }

    public BigDecimal getAbonoMayo() {
        return abonoMayo;
    }

    public BigDecimal getSaldoFinalMayo() {
        return saldoFinalMayo;
    }

    public BigDecimal getSaldoInicialJunio() {
        return saldoInicialJunio;
    }

    public BigDecimal getCargoJunio() {
        return cargoJunio;
    }

    public BigDecimal getAbonoJunio() {
        return abonoJunio;
    }

    public BigDecimal getSaldoFinalJunio() {
        return saldoFinalJunio;
    }

    public BigDecimal getSaldoInicialJulio() {
        return saldoInicialJulio;
    }

    public BigDecimal getCargoJulio() {
        return cargoJulio;
    }

    public BigDecimal getAbonoJulio() {
        return abonoJulio;
    }

    public BigDecimal getSaldoFinalJulio() {
        return saldoFinalJulio;
    }

    public BigDecimal getSaldoInicialAgosto() {
        return saldoInicialAgosto;
    }

    public BigDecimal getCargoAgosto() {
        return cargoAgosto;
    }

    public BigDecimal getAbonoAgosto() {
        return abonoAgosto;
    }

    public BigDecimal getSaldoFinalAgosto() {
        return saldoFinalAgosto;
    }

    public BigDecimal getSaldoInicialSeptiembre() {
        return saldoInicialSeptiembre;
    }

    public BigDecimal getCargoSeptiembre() {
        return cargoSeptiembre;
    }

    public BigDecimal getAbonoSeptiembre() {
        return abonoSeptiembre;
    }

    public BigDecimal getSaldoFinalSeptiembre() {
        return saldoFinalSeptiembre;
    }

    public BigDecimal getSaldoInicialOctubre() {
        return saldoInicialOctubre;
    }

    public BigDecimal getCargoOctubre() {
        return cargoOctubre;
    }

    public BigDecimal getAbonoOctubre() {
        return abonoOctubre;
    }

    public BigDecimal getSaldoFinalOctubre() {
        return saldoFinalOctubre;
    }

    public BigDecimal getSaldoInicialNoviembre() {
        return saldoInicialNoviembre;
    }

    public BigDecimal getCargoNoviembre() {
        return cargoNoviembre;
    }

    public BigDecimal getAbonoNoviembre() {
        return abonoNoviembre;
    }

    public BigDecimal getSaldoFinalNoviembre() {
        return saldoFinalNoviembre;
    }

    public BigDecimal getSaldoInicialDiciembre() {
        return saldoInicialDiciembre;
    }

    public BigDecimal getCargoDiciembre() {
        return cargoDiciembre;
    }

    public BigDecimal getAbonoDiciembre() {
        return abonoDiciembre;
    }

    public BigDecimal getSaldoFinalDiciembre() {
        return saldoFinalDiciembre;
    }
}
