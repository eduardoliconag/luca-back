package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table (name = "detalles_cheques")
public class DetallesCheques {

    @Id
    @Column(name = "id_detalle_cheque")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDetalleCheque;

    @Column(name = "id_cheque")
    private Long idCheque;

    @Column(name = "id_dato_cfdi_xml")
    private Long idDatoCFDIXML;

    @Column(name = "monto_cfdi_xml")
    private BigDecimal motoCFDI;

    @Column(name = "id_abono")
    private Long idAbono;
}
