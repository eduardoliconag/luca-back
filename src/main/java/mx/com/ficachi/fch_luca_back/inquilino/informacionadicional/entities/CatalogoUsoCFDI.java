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
@Table(name = "catalogo_uso_cfdi")
public class CatalogoUsoCFDI {

    @Id
    @Column(name = "id_catalogo_uso_cfdi")
    private Integer idCatalogoUsoCFDI;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "tipo")
    private Integer tipo;

    @Column(name = "estatus")
    private Integer estatus;
}
