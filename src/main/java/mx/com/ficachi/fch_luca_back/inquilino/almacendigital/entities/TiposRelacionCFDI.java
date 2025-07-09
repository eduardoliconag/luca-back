package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tipos_relacion_cfdi")
public class TiposRelacionCFDI {

    @Id
    @Column(name = "id_tipo_relacion_cfdi")
    private String idTipoRelacionCfdi;

    @Column(name = "descripcion")
    private String descripcion;
}
