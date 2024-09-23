package mx.com.ficachi.inquilino.models.catalogoDeCuentas;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Date;

@Entity
@Table(name="catalogo_de_cuentas")
@Immutable
public class CatalogoDeCuentas {

    @Id
    @Column(name = "id_cuenta")
    private Integer idCuenta;

    @Column(name = "cuenta")
    private String cuenta;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "nivel")
    private Integer nivel;

    @Column(name = "cuenta_acomuladora")
    private Integer cuentaAcomuladora;

    @Column(name = "moneda")
    private String moneda;

    @Column(name = "cod_agrupador_sat")
    private Integer codigoAgrupadorSat;

    @Column(name = "naturaleza")
    private String naturaleza;

    public Integer getIdCuenta() {
        return idCuenta;
    }

    public String getCuenta() {
        return cuenta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Integer getNivel() {
        return nivel;
    }

    public Integer getCuentaAcomuladora() {
        return cuentaAcomuladora;
    }

    public String getMoneda() {
        return moneda;
    }

    public Integer getCodigoAgrupadorSat() {
        return codigoAgrupadorSat;
    }

    public String getNaturaleza() {
        return naturaleza;
    }
}
