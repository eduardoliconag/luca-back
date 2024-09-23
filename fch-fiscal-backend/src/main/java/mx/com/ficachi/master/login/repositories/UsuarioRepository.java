package mx.com.ficachi.master.login.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.login.models.entities.Usuario;

@Repository
public interface UsuarioRepository extends CrudRepository<Usuario, Long> {

	Optional<Usuario> findByCorreo(String correo);

	List<Usuario> findByCorreoContaining(String name);

}
