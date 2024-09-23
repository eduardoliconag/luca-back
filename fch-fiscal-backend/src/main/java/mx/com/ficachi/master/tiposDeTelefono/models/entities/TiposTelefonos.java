package mx.com.ficachi.master.tiposDeTelefono.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tipos_telefonos")
public class TiposTelefonos {
    
    @Id
    private Long idTipoTelefono;

    @Column(name = "idCliente")
    private int idCliente;

    @Column(name = "nombreTipo")
    private String nombreTipo;

    @Column(name = "tipoFabrica")
    private int tipoFabrica;

    public Long getIdTipoTelefono() {
        return idTipoTelefono;
    }

    public void setIdTipoTelefono(Long idTipoTelefono) {
        this.idTipoTelefono = idTipoTelefono;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    public int getTipoFabrica() {
        return tipoFabrica;
    }

    public void setTipoFabrica(int tipoFabrica) {
        this.tipoFabrica = tipoFabrica;
    }
}
