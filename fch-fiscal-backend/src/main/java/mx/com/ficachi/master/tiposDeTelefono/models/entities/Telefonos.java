package mx.com.ficachi.master.tiposDeTelefono.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="telefonos")
public class Telefonos {

    @Id
    private Long idTelefono;

    @Column(name = "idTipoTelefono")
    private int idTipoTelefono;

    @Column(name = "idPersona")
    private int idPersona;

    @Column(name = "codigoInternacional")
    private int codigoInternacional;

    @Column(name = "numeroTelefonico")
    private int numeroTelefonico;

    @Column(name = "extension")
    private int extension;

    public Long getIdTelefono() {
        return idTelefono;
    }

    public void setIdTelefono(Long idTelefono) {
        this.idTelefono = idTelefono;
    }

    public int getIdTipoTelefono() {
        return idTipoTelefono;
    }

    public void setIdTipoTelefono(int idTipoTelefono) {
        this.idTipoTelefono = idTipoTelefono;
    }

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public int getCodigoInternacional() {
        return codigoInternacional;
    }

    public void setCodigoInternacional(int codigoInternacional) {
        this.codigoInternacional = codigoInternacional;
    }

    public int getNumeroTelefonico() {
        return numeroTelefonico;
    }

    public void setNumeroTelefonico(int numeroTelefonico) {
        this.numeroTelefonico = numeroTelefonico;
    }

    public int getExtension() {
        return extension;
    }

    public void setExtension(int extension) {
        this.extension = extension;
    }
    
}
