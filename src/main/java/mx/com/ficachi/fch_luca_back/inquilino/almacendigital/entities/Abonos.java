package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "abonos")
@Schema(description = "Entidad abonos")
public class Abonos {

    @Id
    @Column(name = "id_abono")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "id_abono")
    private Long idAbono;

    @Column(name = "fecha_abono")
    @Schema(description = "fecha_abono - yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime fechaAbono;

    @Column(name = "importe")
    @Schema(description = "importe")
    private BigDecimal importe;

    @Column(name = "id_persona")
    @Schema(description = "id_persona")
    private Long idPersona;

    @Column(name = "concepto")
    @Schema(description = "concepto")
    private String concepto;

    @Column(name = "id_anexo_general")
    @Schema(description = "id_anexo_general")
    private Long idAnexoGeneral;
}
