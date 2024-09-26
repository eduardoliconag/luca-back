package mx.com.ficachi.fch_luca_back.master.login.repositories;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	@Transactional(readOnly = true)
	Optional<Usuario> findByCorreo(String correo);

	@Transactional (readOnly = true)
	List<Usuario> findByCorreoContaining(String name);

}
