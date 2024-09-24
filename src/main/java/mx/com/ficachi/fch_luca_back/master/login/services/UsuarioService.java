package mx.com.ficachi.fch_luca_back.master.login.services;


import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface UsuarioService {
    
    List<Usuario> findAll();

    Optional<Usuario> findById(Long id);

    Usuario save(Usuario user);

    void remove(Long id);
}
