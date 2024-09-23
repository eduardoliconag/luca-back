package mx.com.ficachi.master.login.repositories;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.login.models.entities.VistaUsuarios;


@Repository
public interface VistaUsuariosRepository extends JpaRepository<VistaUsuarios, Long> {

	VistaUsuarios findByIdUsuario (Integer idUsuario);

	@Query(value = "SELECT * FROM vista_usuarios", nativeQuery = true)
	List<VistaUsuarios> vistaUsuario();

	@Query(value = "SELECT * FROM vista_usuarios", nativeQuery = true)
	Page<VistaUsuarios> vistaUsuarioPage(Pageable pageable);

	@Query(value = "SELECT * FROM vista_usuarios v WHERE v.nombre_usuario LIKE %:title%", nativeQuery = true)
	Page<VistaUsuarios> findByNombreUsuario(@Param("title") String title, Pageable pageable);

	@Query(value = "SELECT * FROM vista_usuarios v WHERE v.correo LIKE :correo", nativeQuery = true)
	Optional<VistaUsuarios> findByCorreo(@Param("correo") String correo);

	@Query(value = "SELECT * FROM vista_usuarios WHERE id_usuario = :id", nativeQuery = true)
	Optional<VistaUsuarios> findByIdUsuario(@Param("id") Long id);

	/**Query para solicitar el Json con la lista de empresas en base al correo*/
	@Query(value = "SELECT vu.nombre_persona as nombre, e.url as url FROM vista_usuarios vu "
			+ "left join empresas e on vu.id_cliente = e.id_cliente "
			+ "where vu.correo = :correo", nativeQuery = true)

	/**en lugar de usar JSON, utiliza el MAP*/
	List<Map<String, Object>> busquedaEmpresas(@Param("correo") String correo);

	/**Query para solicitar el Json con la lista del ejercicio actual de la empresa según el correo*/
	@Query(value = "SELECT e.ejercicio_activo as ejercicio " +
			"FROM vista_usuarios vu  " +
			"LEFT JOIN empresas e on vu.id_cliente = e.id_cliente  "
			+ "where vu.correo = :correo", nativeQuery = true)

	/**en lugar de usar JSON, utiliza el MAP*/
	List<Map<String, Object>> busquedaEjercicio(@Param("correo") String correo);


	@Query(value = """
				Select vu.id_usuario
				from vista_usuarios vu 
				where vu.correo = :correo
				""", nativeQuery = true)
	Integer findIdUsuarioByCorreo(@Param("correo") String correo);
}