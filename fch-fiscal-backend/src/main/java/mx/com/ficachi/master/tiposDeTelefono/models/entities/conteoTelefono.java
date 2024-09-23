package mx.com.ficachi.master.tiposDeTelefono.models.entities;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "VistaConteoTelefonos")
@Immutable
public class conteoTelefono {
    
    @Id
    private Long idTipoTelefono;

    @Column
    private int idCliente;

    @Column
    private String nombreTipo;

    @Column
    private int tipoFabrica;

    @Column
    private int vecesUsado;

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

    public int getVecesUsado() {
        return vecesUsado;
    }

    public void setVecesUsado(int vecesUsado) {
        this.vecesUsado = vecesUsado;
    }

}
