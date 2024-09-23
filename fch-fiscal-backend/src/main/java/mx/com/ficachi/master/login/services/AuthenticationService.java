package mx.com.ficachi.master.login.services;

import mx.com.ficachi.inquilino.utilities.UsuarioActual;
import mx.com.ficachi.master.login.models.entities.VistaUsuarios;
import mx.com.ficachi.master.login.repositories.VistaUsuariosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    @Autowired
    private VistaUsuariosRepository vistaUsuariosRepository;

    @Autowired
    private UsuarioActual usuarioActual; // Asegúrate de inyectar UsuarioActual

    public void usuarioAutenticado(String correo) {
        VistaUsuarios usuario = vistaUsuariosRepository.findByCorreo(correo).orElseThrow();
    }
}