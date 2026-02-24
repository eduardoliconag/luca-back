package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "abonos")
public class Abonos {

    @Id
    @Column(name = "id_abono")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAbono;

    @Column(name = "fecha_abono")
    private LocalDateTime fechaAbono;

    @Column(name = "importe")
    private BigDecimal importe;

    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "concepto")
    private String concepto;

    @Column(name = "id_anexo_general")
    private Long idAnexoGeneral;
}
