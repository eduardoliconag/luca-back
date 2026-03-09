package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "cheques")
public class Cheques {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cheque")
    private Integer idCheque;

    @Column(name = "fecha_expedicion", nullable = false)
    private LocalDateTime fechaExpedicion;

    @Column(name = "importe", nullable = false, precision = 24, scale = 6)
    private BigDecimal importe;

    @Column(name = "beneficiario", nullable = false, length = 255)
    private String beneficiario;

    @Column(name = "id_cuenta_bancaria", nullable = false)
    private Integer idCuentaBancaria;

    @Column(name = "no_operacion", nullable = false, length = 45)
    private String noOperacion;

    @Column(name = "referencia", length = 255)
    private String referencia;

    @Column(name = "concepto", columnDefinition = "TEXT")
    private String concepto;

    /**
     * 1 = Vinculado
     * 2 = Vinculado Parcialmente
     * 3 = Sin Vincular
     */
    @Column(name = "estatus", nullable = false)
    private Integer estatus = 3;

}
