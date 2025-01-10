package mx.com.ficachi.fch_luca_back.master.login.repositories;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	@Transactional ( readOnly = true )
	@Query(value = """
			SELECT * FROM fch_luca_general.usuario_general WHERE correo = :correo
            """,nativeQuery = true )
	Optional<Usuario> findPorCorreo(String correo);

	@Transactional ( readOnly = true )
	@Query(value = """
			SELECT COUNT(*) > 0 FROM fch_luca_general.usuario_general WHERE correo = :correo
            """,nativeQuery = true )
	int existsPorCorreo(String correo);

	@Transactional ( readOnly = true )
	@Query(value = """
			SELECT * FROM fch_luca_general.usuario_general WHERE id_usuario_general = :idUsuario
            """,nativeQuery = true )
	int existsPorIdUsuario(Long idUsuario);

	@Transactional (readOnly = true)
	@Query( value = """
			SELECT
		    CONCAT(CONCAT(nombre,' '),
			IF(nombres IS NULL,'',CONCAT(nombres,' ')),
			CONCAT(primer_apellido,' '),
			IF(segundo_apellido IS NULL,'',CONCAT(segundo_apellido))
			) AS nombre_completo,
				correo,
				tipo_usuario
			FROM
				fch_luca_general.usuario_general
			WHERE
				(    CONCAT(CONCAT(nombre,' '),
			 IF(nombres IS NULL,'',CONCAT(nombres,' ')),
			 CONCAT(primer_apellido,' '),
			 IF(segundo_apellido IS NULL,'',CONCAT(segundo_apellido))
			 )) COLLATE utf8mb4 LIKE CONCAT('%',:nombres, '%')
			ORDER BY nombre_completo
			""",nativeQuery = true )
	List<Map<String,Object>> obtenerUsuariosPorNombre(@Param ("nombres") String nombre);

	@Transactional (readOnly = true)
	@Query(value = """
			SELECT
					CONCAT(CONCAT(nombre,' '),
					IF(nombres IS NULL,'',CONCAT(nombres,' ')),
					CONCAT(primer_apellido,' '),
					IF(segundo_apellido IS NULL,'',CONCAT(segundo_apellido))
					) AS nombre_completo,
				correo,
			    tipo_usuario
			FROM
			    fch_luca_general.usuario_general
			    WHERE correo LIKE CONCAT('%',:correo,'%')
			    ORDER BY nombre_completo
			""", nativeQuery = true)
	List<Map<String,Object>> obtenerUsuariosPorCorreo(@Param ("correo") String correo);

	@Transactional (readOnly = true)
	@Query( value = """
			SELECT
			    id_usuario_general,
			    CONCAT(
			        CONCAT(nombre, ' '),
			        IF(nombres IS NULL, '', CONCAT(nombres, ' ')),
			        CONCAT(primer_apellido, ' '),
			        IF(segundo_apellido IS NULL, '', CONCAT(segundo_apellido))
			    ) AS nombre_completo,
			    correo,
			    tipo_usuario
			FROM
			    fch_luca_general.usuario_general
			WHERE
			    id_cliente = :idCliente
			    AND estatus = 1
			    AND (
			        LOWER(correo) COLLATE utf8mb4_general_ci LIKE LOWER(CONCAT('%', :buscarpor, '%'))
			        OR LOWER(
			            CONCAT(
			                CONCAT(nombre, ' '),
			                IF(nombres IS NULL, '', CONCAT(nombres, ' ')),
			                CONCAT(primer_apellido, ' '),
			                IF(segundo_apellido IS NULL, '', CONCAT(segundo_apellido))
			            )
			        ) COLLATE utf8mb4_general_ci LIKE LOWER(CONCAT('%', :buscarpor, '%'))
			    )
			ORDER BY
			    nombre_completo;
			""", nativeQuery = true)
	Page<Map<String, Object >> buscarPorNombreOCorreo(@Param ("buscarpor")String buscarPor,
													  @Param ("idCliente")Long idCliente,
													  Pageable pageable);

	@Query(value = """
			SELECT COLUMN_TYPE
			FROM INFORMATION_SCHEMA.COLUMNS
			WHERE TABLE_NAME = 'usuario_general' AND COLUMN_NAME = 'tipo_usuario';
					""", nativeQuery = true)
	String obtenerTiposDeUsuario();

	@Modifying
	@Transactional
	@Query (value = """
			UPDATE fch_luca_general.usuario_general SET permisos = :permisos WHERE id_usuario_general = :idUsuario;
			""", nativeQuery = true)
	void asignarPermisos (@Param ("permisos")String permisos, @Param ("idUsuario") Long idUsuario);

	@Query(value = """
			SELECT
			*
			FROM
				(SELECT
				id_usuario_general,
				CONCAT(CONCAT(nombre,' '),
					IF(nombres IS NULL,'',CONCAT(nombres,' ')),
					CONCAT(primer_apellido,' '),
					IF(segundo_apellido IS NULL,'',CONCAT(segundo_apellido))
					) AS nombre_completo,
				correo,
				tipo_usuario,
				id_cliente
				FROM fch_luca_general.usuario_general) tablaUsuario
				WHERE
				(:correo IS NULL OR correo LIKE CONCAT('%',:correo,'%'))
				AND (:nombre IS NULL OR nombre_completo  COLLATE utf8mB4_general_ci LIKE CONCAT('%',:nombre,'%'))
				AND id_cliente = :idCliente
				ORDER BY nombre_completo
			""", nativeQuery = true)
	Page<Map<String, Object>> obtenerUsuario(@Param ("nombre")String nombre, @Param("correo")String correo,
											 @Param ("idCliente")Long idCliente, Pageable pageable);

	/**
	 * Elimina al usuario dado.
	 * @param idUsuario - Identificador del usuario a eliminar.
	 */
	@Modifying
	@Transactional
	@Query (value = """
			DELETE FROM fch_luca_general.usuario_general WHERE id_usuario_general = :idUsuario;
			""", nativeQuery = true)
	void eliminarUsuarioPorId (@Param ("idUsuario") Long idUsuario);
}