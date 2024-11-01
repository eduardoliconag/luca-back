package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import jakarta.persistence.*;

@Entity
@Table (name = "sucursales")
public class Sucursal {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column (name = "id_sucursal")
    private Long idSucursal;

    @Column (name = "nombre_sucursal")
    private String nombreSucursal;

    public Long getIdSucursal() {
        return idSucursal;
    }

    public void setIdSucursal(Long idSucursal) {
        this.idSucursal = idSucursal;
    }

    public String getNombreSucursal() {
        return nombreSucursal;
    }

    public void setNombreSucursal(String nombreSucursal) {
        this.nombreSucursal = nombreSucursal;
    }
}
