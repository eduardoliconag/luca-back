package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioActual {

    //Utilizado para poder inyectarlo en controller de empresas y  generar un usuario con un tenant nuevo
    private String ejercicioActivo;
    private Usuario usuario;

    public String getCorreo() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public String getEjercicioActivo() {
        return ejercicioActivo;
    }

    public void setEjercicioActivo(String ejercicioActivo) {
        this.ejercicioActivo = ejercicioActivo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
