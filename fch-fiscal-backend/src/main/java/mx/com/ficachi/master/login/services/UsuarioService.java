package mx.com.ficachi.master.login.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import mx.com.ficachi.master.login.models.entities.Usuario;

@Service
public interface UsuarioService {
    
    List<Usuario> findAll();

    Optional<Usuario> findById(Long id);

    Usuario save(Usuario user);

    void remove(Long id);
}
