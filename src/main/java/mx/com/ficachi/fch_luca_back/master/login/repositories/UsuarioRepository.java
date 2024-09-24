package mx.com.ficachi.fch_luca_back.master.login.repositories;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends CrudRepository<Usuario, Long> {

	Optional<Usuario> findByCorreo(String correo);

	List<Usuario> findByCorreoContaining(String name);

}
