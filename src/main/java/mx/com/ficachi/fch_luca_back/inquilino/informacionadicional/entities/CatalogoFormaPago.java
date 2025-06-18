package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "catalogo_forma_pago")
public class CatalogoFormaPago {

    @Id
    @Column(name = "id_catalogo_forma_pago")
    private String idCatalogoFormaPago;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "tipo")
    private Integer tipo;

    @Column(name = "estatus")
    private Integer estatus;
}
