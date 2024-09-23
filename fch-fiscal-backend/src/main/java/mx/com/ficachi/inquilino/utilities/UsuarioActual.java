package mx.com.ficachi.inquilino.utilities;

import mx.com.ficachi.master.login.models.entities.VistaUsuarios;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioActual {

    private String ejercicioActivo;
    private VistaUsuarios usuario;

    public String getCorreo() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public String getEjercicioActivo() {
        return ejercicioActivo;
    }

    public void setEjercicioActivo(String ejercicioActivo) {
        this.ejercicioActivo = ejercicioActivo;
    }

    public VistaUsuarios getUsuario() {
        return usuario;
    }

    public void setUsuario(VistaUsuarios usuario) {
        this.usuario = usuario;
    }
}
