package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "claves_productos_servicios")
public class ClavesProductosServicios {

    @Id
    @Column(name = "id_claves_productos_servicios")
    private String idClavesProductosServicios;

    @Column(name = "descripcion")
    private String descripcion;
}
