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

	/**
	 * Retorna una lista de los usuarios activos que le pertenecen a una empresa y cumplen con los filtros.
	 * @param nombre Cadena que filtra por nombre.
	 * @param correo Cadena que filtra por correo.
	 * @param idEmpresa Identificador de la empresa que busca a sus usuarios.
	 */
	@Transactional (readOnly = true)
	@Query( value = """
			SELECT CONCAT_WS(' ', uG.nombre, uG.nombres, uG.primer_apellido, uG.segundo_apellido) AS nombre_completo,
					uG.correo, uG.id_usuario_general, uE.id_usuario_empresa, uG.tipo_usuario
				FROM fch_luca_general.usuarios_empresas uE
					LEFT JOIN fch_luca_general.usuario_general uG ON uG.id_usuario_general = uE.id_usuario_general
				WHERE uE.estatus = 1 AND uE.id_empresa = :idEmpresa AND CONCAT_WS(' ', uG.nombre, uG.nombres, 
					uG.primer_apellido, uG.segundo_apellido) LIKE CONCAT('%', :nombre, '%') AND uG.correo LIKE 
					CONCAT('%', :correo, '%') ORDER BY nombre_completo
			""", nativeQuery = true)
	Page<Map<String, Object >> buscarPorNombreOCorreo(@Param ("nombre")String nombre, @Param("correo")String correo,
													  @Param ("idEmpresa")Long idEmpresa, Pageable pageable);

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

	/**
	 * Retorna los usuarios activos que cumplan con el filtro y no sean de tipo Fábrica.
	 * @param filtro Cadena para filtrar por nombre o correo.
	 */
	@Query(value = """
			SELECT correo, CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido) AS nombre_completo,
				id_usuario_general, tipo_usuario, id_cliente
				FROM fch_luca_general.usuario_general
			    WHERE (CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido) LIKE CONCAT('%', :filtro, '%') OR
					correo LIKE CONCAT('%', :filtro, '%')) AND tipo_usuario != 'Fábrica' AND estatus = 1
				ORDER BY nombre_completo
			""", nativeQuery = true)
	Page<Map<String, Object>> obtenerUsuario(@Param("filtro") String filtro, Pageable pageable);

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

	@Transactional ( readOnly = true )
	@Query(value = """
			SELECT id_usuario_general FROM fch_luca_general.usuario_general WHERE correo = :correo
            """,nativeQuery = true )
	Long findIDPorCorreo(String correo);

	/**
	 * Actualiza la última conexión del usuario con el correo dado.
	 * @param correo - Correo del usuario a modificar.
	 * @param fecha - Nueva fecha de última conexión.
	 */
	@Modifying
	@Transactional
	@Query(value = """
        UPDATE fch_luca_general.usuario_general 
        SET ultima_conexion = :fecha 
        WHERE correo = :correo
        """, nativeQuery = true)
	void cambiarUltimaConexion(@Param("correo") String correo, @Param("fecha") String fecha);

	@Transactional ( readOnly = true )
	@Query(value = """
			SELECT * from fch_luca_general.usuario_general where id_usuario_general = :id
			""", nativeQuery = true)
	Usuario buscarUsuarioPorId(@Param("id") Long id);

	@Transactional ( readOnly = true )
	@Query(value = """
			SELECT id_usuario_general,
			CONCAT(nombre, ' ', IFNULL(CONCAT(nombres, ' '), ''), primer_apellido, ' ', IFNULL(segundo_apellido, '')) AS nombre,
			correo, tipo_usuario, ultima_conexion,
			(SELECT Count(*) from fch_luca_general.usuarios_empresas ue where ue.id_usuario_general = ug.id_usuario_general) as totalEmpresas,
			estatus
			from fch_luca_general.usuario_general ug
			WHERE (:nombre IS NULL OR
			LOWER(CONCAT(nombre, ' ', IFNULL(CONCAT(nombres, ' '), ''), primer_apellido, ' ', IFNULL(segundo_apellido, '')))
			LIKE LOWER(CONCAT('%', :nombre, '%')))
			AND (:correo IS NULL OR correo LIKE %:correo%)
			AND (:tipoUsuario IS NULL OR tipo_usuario LIKE %:tipoUsuario%)
			AND estatus = :estatus
			""", nativeQuery = true)
	Page<Map<String, Object>> listaDeUsuarios(@Param("nombre") String nombre, @Param("correo") String correo,
			@Param("tipoUsuario") String tipoUsuario, @Param("estatus") int estatus, Pageable pageable);

	@Transactional
	@Modifying
	@Query(value = """
			UPDATE fch_luca_general.usuario_general SET estatus = IF(estatus = 1, 0, 1) WHERE id_usuario_general = :idUsuarioGeneral
			""", nativeQuery = true)
	void cambiarEstatus(@Param("idUsuarioGeneral") long idUsuarioGeneral);

	@Transactional ( readOnly = true )
	@Query(value = """
			SELECT
			  ug.id_usuario_general, correo, nombre,
			  nombres, primer_apellido, segundo_apellido,
			  tipo_usuario, permisos,
			  (
			    SELECT GROUP_CONCAT(e2.id_empresa SEPARATOR ',')
			    FROM fch_luca_general.usuarios_empresas ue2
			    JOIN fch_luca_general.empresas e2 ON ue2.id_empresa = e2.id_empresa
			    WHERE ue2.id_usuario_general = ug.id_usuario_general
			  ) AS empresas_asignadas
			FROM fch_luca_general.usuario_general ug
			WHERE ug.id_usuario_general = :id
			GROUP BY ug.id_usuario_general, correo,
			  nombre, nombres, primer_apellido,
			  segundo_apellido, tipo_usuario, permisos
			""", nativeQuery = true)
	Map<String, Object> obtenerUsuarioPorId(@Param("id") Long id);




}