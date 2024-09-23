package mx.com.ficachi.master.tiposDeDomicilio.models.entities;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "VistaConteoDomicilios")
@Immutable
public class conteoDomicilio {
    
    @Id
    private Long idTipoDomicilio;

    @Column
    private int idCliente;

    @Column
    private String nombreTipo;

    @Column
    private int tipoFabrica;

    @Column
    private int vecesUsado;

    public Long getIdTipoDomicilio() {
        return idTipoDomicilio;
    }

    public void setIdTipoDomicilio(Long idTipoDomicilio) {
        this.idTipoDomicilio = idTipoDomicilio;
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
