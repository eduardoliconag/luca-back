package mx.com.ficachi.master.tiposDeCorreo.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="correos")
public class Correos {
    
    @Id
    private int idCorreo;

    @Column(name = "idTipoCorreo")
    private int idTipoCorreo;

    @Column(name = "idPersona")
    private int idPersona;

    @Column(name = "correo")
    private String correo;

    public int getIdCorreo() {
        return idCorreo;
    }

    public void setIdCorreo(int idCorreo) {
        this.idCorreo = idCorreo;
    }

    public int getIdTipoCorreo() {
        return idTipoCorreo;
    }

    public void setIdTipoCorreo(int idTipoCorreo) {
        this.idTipoCorreo = idTipoCorreo;
    }

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
