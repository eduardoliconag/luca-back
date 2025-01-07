package mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface EmpresaRepository extends JpaRepository <Empresa, Long> {

    Optional<Empresa> findByIdEmpresa (Long idEmpresa );
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT
                razon_social as nombre_empresa, url
            FROM
                fch_luca_general.moral
                    INNER JOIN
                empresas ON empresas.id_persona = moral.id_persona
                    INNER JOIN
                usuario_general ON usuario_general.id_cliente = empresas.id_cliente
                WHERE correo LIKE :correo;
            """,nativeQuery = true )
    List<Map<String, Object>> obtenerEmpresa(@Param( "correo" ) String correo);

    @Transactional
    @Query (value = """
            SELECT id_empresa FROM empresas WHERE empresas.url= :url
            """, nativeQuery = true)
    public Long obtenerEmpresaPorUrl (@Param ("url")String url);

    @Query (value = """
            SELECT id_cliente FROM usuario_general WHERE correo LIKE :correo;
           """, nativeQuery = true)
    Long obtenerIdClientePorCorreo(@Param( "correo" ) String correo);

    @Transactional ( readOnly = true )
    Optional<Empresa> findByIdCliente(Long id);

    @Transactional ( readOnly = true )
    Optional<Empresa> findByUrl (String nombre);

    @Query(value = """
            SELECT estatus FROM empresas INNER JOIN (SELECT
                        personas.id_persona,rfc,CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido) AS nombre_completo
            FROM
               fisica
                    INNER JOIN
                personas ON fisica.id_persona = personas.id_persona
            WHERE
            	CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido) LIKE
                CONCAT_WS(' ', :nombre,:nombres,:primerApellido,:segundoApellido)) AS datosFisica ON empresas.id_persona = datosFisica.id_persona
                WHERE empresas.url = CONCAT('fch_luca_',:rfc)
                AND
                estatus = 0;
            """, nativeQuery = true)
    Optional<Integer> estatusEmpresaFisica(@Param ("nombre") String nombre, @Param ("nombres")String nombres,
                       @Param ("primerApellido")String primerApellido, @Param ("segundoApellido")String segundoApellido,
                       @Param ("rfc")String rfc);


    @Query(value = """
SELECT estatus, url FROM empresas INNER JOIN (SELECT
			personas.id_persona,rfc,razon_social AS nombre_completo
FROM
	moral
		INNER JOIN
	personas ON moral.id_persona = personas.id_persona
WHERE
	razon_social LIKE
	:razonSocial) AS datosMoral ON empresas.id_persona = datosMoral.id_persona
	WHERE empresas.url = CONCAT('fch_luca_',:rfc) AND empresas.estatus= 0;
            """, nativeQuery = true)
    Optional<Integer> estatusEmpresaMoral(@Param ("razonSocial") String razonSocial,
                             @Param ("rfc")String rfc);

    @Transactional (readOnly = true)
    @Query (value = """
        
        SELECT
            empresas.id_empresa,
            empresas.url,
            fisica.nombre,
            fisica.nombres,
            fisica.primer_apellido,
            fisica.segundo_apellido,
            grupos_empresas.id_grupo_empresa,
            grupos_empresas.id_grupo,
            DATE_FORMAT(empresas.fecha_operacion, '%Y-%m-%d') AS fecha_operacion, -- Formateo de la fecha
            DATE_FORMAT(empresas.fecha_uso, '%Y-%m-%d') AS fecha_uso, -- Formateo de la fecha,
            clientes.id_cliente,
            clientes.nombre_cliente,
            clientes.correo_electronico,
            clientes.persona_encargada,
            clientes.estatus AS estatus_cliente,
            personas.tipo AS tipo_persona,
            personas.rfc,
            personas.id_persona,
            personas.nombre_comercial,
            domicilios.calle,
            domicilios.no_exterior,
            domicilios.no_interior,
            domicilios.entre_entre,
            domicilios.colonia_fraccionamiento,
            domicilios.cp,
            domicilios.ciudad_poblacion_comunidad,
            domicilios.municipio_delegacion,
            domicilios.estado,
            domicilios.pais,
            domicilios.referencia,
            GROUP_CONCAT( DISTINCT tipos_regimenes.nombre_tipo) AS regimen_fiscal,
            GROUP_CONCAT( DISTINCT regimenes_fiscales.id_tipo_regimen) AS id_tipo_regimen,
            IFNULL(GROUP_CONCAT( DISTINCT usuarios_empresas.id_usuario_general), '') AS id_usuario_general
        FROM
            empresas
                LEFT JOIN
            personas ON empresas.id_persona = personas.id_persona
                LEFT JOIN
            fisica ON personas.id_persona = fisica.id_persona
                LEFT JOIN
            grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                LEFT JOIN
            regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
                LEFT JOIN
            usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
                LEFT JOIN
            clientes ON clientes.id_cliente = empresas.id_cliente
                LEFT JOIN
            domicilios ON domicilios.id_empresa = empresas.id_empresa
                LEFT JOIN 
            tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
           
            WHERE empresas.id_empresa = :idEmpresa
            GROUP BY
                empresas.id_empresa,
                empresas.url,
                fisica.nombre,
                fisica.nombres,
                fisica.primer_apellido,
                fisica.segundo_apellido,
                grupos_empresas.id_grupo_empresa,
                grupos_empresas.id_grupo,
                empresas.fecha_operacion,
                empresas.fecha_uso,
                clientes.id_cliente,
                clientes.nombre_cliente,
                clientes.correo_electronico,
                clientes.persona_encargada,
                clientes.estatus,
                personas.tipo,
                personas.rfc,
                personas.id_persona,
                personas.nombre_comercial,
                domicilios.calle,
                domicilios.no_exterior,
                domicilios.no_interior,
                domicilios.entre_entre,
                domicilios.colonia_fraccionamiento,
                domicilios.cp,
                domicilios.ciudad_poblacion_comunidad,
                domicilios.municipio_delegacion,
                domicilios.estado,
                domicilios.pais,
                domicilios.referencia;
            """, nativeQuery = true)
    Map<String,Object> obtenerAltaEmpresaFisica(@Param ("idEmpresa") Long idEmpresa);

    @Transactional (readOnly = true)
    @Query(value ="""
         SELECT
                empresas.id_empresa,
                moral.id_moral,
                moral.id_persona,
                moral.id_regimen_societario,
                moral.razon_social,
                regimenes_societario.nombre_regimen_societario,
                grupos_empresas.id_grupo_empresa,
                grupos_empresas.id_grupo,
                DATE_FORMAT(empresas.fecha_operacion, '%Y-%m-%d') AS fecha_operacion, -- Formateo de la fecha
                DATE_FORMAT(empresas.fecha_uso, '%Y-%m-%d') AS fecha_uso, -- Formateo de la fecha,
                clientes.id_cliente,
                clientes.nombre_cliente,
                clientes.estatus AS estatus_cliente,
                personas.tipo AS tipo_persona,
                personas.rfc,
                personas.id_persona,
                personas.nombre_comercial,
                domicilios.calle,
                domicilios.no_exterior,
                domicilios.no_interior,
                domicilios.entre_entre,
                domicilios.colonia_fraccionamiento,
                domicilios.cp,
                domicilios.ciudad_poblacion_comunidad,
                domicilios.municipio_delegacion,
                domicilios.estado,
                domicilios.pais,
                domicilios.referencia,
                tipos_regimenes.nombre_tipo AS regimen_fiscal,
                regimenes_fiscales.id_tipo_regimen,
                IFNULL(GROUP_CONCAT( DISTINCT usuarios_empresas.id_usuario_general), '') AS id_usuario_general
            FROM
                empresas
                    LEFT JOIN
                personas ON empresas.id_persona = personas.id_persona
                    LEFT JOIN
                moral ON personas.id_persona = moral.id_persona
                    LEFT JOIN
                grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                    LEFT JOIN
                regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
                    LEFT JOIN
                usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
                    LEFT JOIN
                clientes ON clientes.id_cliente = empresas.id_cliente
                    LEFT JOIN
                domicilios ON domicilios.id_empresa = empresas.id_empresa
                    LEFT JOIN
                regimenes_societario ON regimenes_societario.id_regimen_societario = moral.id_regimen_societario
                    LEFT JOIN 
                tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
              
                WHERE empresas.id_empresa = :idEmpresa
               
                GROUP BY
                    empresas.id_empresa,
                    empresas.url,
                    moral.id_moral,
                    moral.id_persona,
                    moral.id_regimen_societario,
                    moral.razon_social,
                    regimenes_societario.nombre_regimen_societario,
                    regimenes_fiscales.id_tipo_regimen,
                    tipos_regimenes.nombre_tipo,
                    grupos_empresas.id_grupo_empresa,
                    grupos_empresas.id_grupo,
                    empresas.fecha_operacion,
                    empresas.fecha_uso,
                    clientes.id_cliente,
                    clientes.nombre_cliente,
                    clientes.correo_electronico,
                    clientes.persona_encargada,
                    clientes.estatus,
                    personas.tipo,
                    personas.id_persona,
                    personas.rfc,
                    domicilios.calle,
                    domicilios.no_exterior,
                    domicilios.no_interior,
                    domicilios.entre_entre,
                    domicilios.colonia_fraccionamiento,
                    domicilios.cp,
                    domicilios.ciudad_poblacion_comunidad,
                    domicilios.municipio_delegacion,
                    domicilios.estado,
                    domicilios.pais,
                    domicilios.referencia;
            """, nativeQuery = true)
    Map<String,Object> obtenerAltaEmpresaMoral(@Param ("idEmpresa") Long idEmpresa);

    @Transactional (readOnly = true)
    @Query(value = """
            SELECT
            		empresas.id_empresa,
            		empresas.ejercicio_activo,
            		empresas.url,
            		empresas.ejercicio_activo,
            		empresas.periodo_activo,
            		fisica.id_fisica,
            		fisica.nombre,
            		fisica.nombres,
            		fisica.primer_apellido,
            		fisica.segundo_apellido,
            		grupos_empresas.id_grupo_empresa,
            		grupos_empresas.id_grupo,
            		grupos_empresas.id_empresa AS id_empresa_grupo_empresa,
            		DATE_FORMAT(empresas.fecha_operacion, '%Y-%m-%d') AS fecha_operacion, -- Formateo de la fecha
            		DATE_FORMAT(empresas.fecha_uso, '%Y-%m-%d') AS fecha_uso, -- Formateo de la fecha,
            		domicilios.id_domicilio,
            		domicilios.calle,
                    domicilios.no_exterior,
                    domicilios.no_interior,
                    domicilios.entre_entre,
                    domicilios.colonia_fraccionamiento,
                    domicilios.cp,
                    domicilios.ciudad_poblacion_comunidad,
                    domicilios.municipio_delegacion,
                    domicilios.estado,
                    domicilios.pais,
                    domicilios.referencia,
                    GROUP_CONCAT( DISTINCT tipos_regimenes.nombre_tipo) AS regimen_fiscal,
                    GROUP_CONCAT( DISTINCT regimenes_fiscales.id_tipo_regimen) AS id_tipo_regimen,
                    IFNULL(GROUP_CONCAT( DISTINCT usuarios_empresas.id_usuario_general), '') AS id_usuario_general,
            		clientes.id_cliente,
            		clientes.nombre_cliente,
            		clientes.estatus AS estatus_cliente,
            		clientes.correo_electronico,
                    clientes.persona_encargada,
            		personas.tipo AS tipo_persona,
            		personas.rfc,
            		personas.id_persona,
            		personas.nombre_comercial
            		FROM
            		empresas
            		LEFT JOIN
            		personas ON empresas.id_persona = personas.id_persona
            		LEFT JOIN
            		fisica ON personas.id_persona = fisica.id_persona
            		LEFT JOIN
            		grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
            		LEFT JOIN
            		regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
            		LEFT JOIN
            		usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
            		LEFT JOIN
            		clientes ON clientes.id_cliente = empresas.id_cliente
                    LEFT JOIN
                    domicilios ON domicilios.id_empresa = empresas.id_empresa
                    LEFT JOIN
                    tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
            		WHERE empresas.id_empresa = :idEmpresa
            
            		GROUP BY
            		empresas.id_empresa,
            		empresas.ejercicio_activo,
            		empresas.url,
            		empresas.ejercicio_activo,
            		empresas.periodo_activo,
            		grupos_empresas.id_grupo_empresa,
            		grupos_empresas.id_grupo,
            		grupos_empresas.id_empresa,
            		empresas.fecha_operacion,
            		empresas.fecha_uso,
            		fisica.id_fisica,
            		fisica.nombre,
            		fisica.nombres,
            		fisica.primer_apellido,
            		fisica.segundo_apellido,
            		clientes.id_cliente,
            		clientes.nombre_cliente,
            		clientes.estatus,
            		clientes.correo_electronico,
                    clientes.persona_encargada,
            		personas.tipo,
            		personas.rfc,
            		personas.id_persona,
            		personas.nombre_comercial,
            		domicilios.id_domicilio,
            		domicilios.calle,
                    domicilios.no_exterior,
                    domicilios.no_interior,
                    domicilios.entre_entre,
                    domicilios.colonia_fraccionamiento,
                    domicilios.cp,
                    domicilios.ciudad_poblacion_comunidad,
                    domicilios.municipio_delegacion,
                    domicilios.estado,
                    domicilios.pais,
                    domicilios.referencia;
            """, nativeQuery = true)
    Map<String,Object> obtenerEntidadesEmpresaFisica(@Param ("idEmpresa")Long idEmpresa);

    @Transactional (readOnly = true)
    @Query (value = """
                   SELECT
                        empresas.id_empresa,
                        empresas.ejercicio_activo,
                        empresas.url,
                        empresas.ejercicio_activo,
                        empresas.periodo_activo,
                        moral.id_moral,
                        moral.id_persona,
                        moral.id_regimen_societario,
                        moral.razon_social,
                        regimenes_societario.nombre_regimen_societario,
                        grupos_empresas.id_grupo_empresa,
                        grupos_empresas.id_grupo,
                        grupos_empresas.id_empresa AS id_empresa_grupo_empresa,
                        DATE_FORMAT(empresas.fecha_operacion, '%Y-%m-%d') AS fecha_operacion, -- Formateo de la fecha
                        DATE_FORMAT(empresas.fecha_uso, '%Y-%m-%d') AS fecha_uso, -- Formateo de la fecha,
                        domicilios.id_domicilio,
                        domicilios.calle,
                        domicilios.no_exterior,
                        domicilios.no_interior,
                        domicilios.entre_entre,
                        domicilios.colonia_fraccionamiento,
                        domicilios.cp,
                        domicilios.ciudad_poblacion_comunidad,
                        domicilios.municipio_delegacion,
                        domicilios.estado,
                        domicilios.pais,
                        domicilios.referencia,
                        tipos_regimenes.nombre_tipo AS regimen_fiscal,
                        regimenes_fiscales.id_tipo_regimen,
                        IFNULL(GROUP_CONCAT( DISTINCT usuarios_empresas.id_usuario_general), '') AS id_usuario_general,
                        clientes.id_cliente,
                        clientes.nombre_cliente,
                        clientes.estatus AS estatus_cliente,
                        clientes.correo_electronico,
                        clientes.persona_encargada,
                        personas.tipo AS tipo_persona,
                        personas.rfc,
                        personas.id_persona,
                        personas.nombre_comercial
                    FROM
                        empresas
                            LEFT JOIN
                        personas ON empresas.id_persona = personas.id_persona
                            LEFT JOIN
                        moral ON personas.id_persona = moral.id_persona
                            LEFT JOIN
                        grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                            LEFT JOIN
                        regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
                            LEFT JOIN
                        usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
                            LEFT JOIN
                        clientes ON clientes.id_cliente = empresas.id_cliente
                            LEFT JOIN
                        domicilios ON domicilios.id_empresa = empresas.id_empresa
                            LEFT JOIN
                        regimenes_societario ON regimenes_societario.id_regimen_societario = moral.id_regimen_societario
                            LEFT JOIN
                        tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
                        
                        WHERE empresas.id_empresa = :idEmpresa
            
                        GROUP BY
                            empresas.id_empresa,
                            empresas.ejercicio_activo,
                            empresas.url,
            				empresas.ejercicio_activo,
            				empresas.periodo_activo,
            				moral.id_moral,
            				moral.id_persona,
            				moral.id_regimen_societario,
            				moral.razon_social,
            				regimenes_societario.nombre_regimen_societario,
                            regimenes_fiscales.id_tipo_regimen,
                            tipos_regimenes.nombre_tipo,
                            grupos_empresas.id_grupo_empresa,
                            grupos_empresas.id_grupo,
                            grupos_empresas.id_empresa,
                            empresas.fecha_operacion,
                            empresas.fecha_uso,
                            clientes.id_cliente,
                            clientes.nombre_cliente,
                            clientes.estatus,
                            clientes.correo_electronico,
                            clientes.persona_encargada,
                            personas.tipo,
                            personas.rfc,
                            personas.id_persona,
                            personas.nombre_comercial,
                            domicilios.id_domicilio,
                            domicilios.calle,
                            domicilios.no_exterior,
                            domicilios.no_interior,
                            domicilios.entre_entre,
                            domicilios.colonia_fraccionamiento,
                            domicilios.cp,
                            domicilios.ciudad_poblacion_comunidad,
                            domicilios.municipio_delegacion,
                            domicilios.estado,
                            domicilios.pais,
                            domicilios.referencia;
            """, nativeQuery = true)
    Map<String,Object> obtenerEntidadesEmpresaMoral(@Param ("idEmpresa")Long idEmpresa);

    @Transactional(readOnly = true)
    @Query(value = """
          SELECT *
             FROM (
                 SELECT
                     empresas.id_empresa,
                     IFNULL(fisica.id_fisica, moral.id_moral) AS idTipo,
                     CASE
                         WHEN (TRIM(nombre) IS NULL OR TRIM(nombre) = '')\s
                              AND (TRIM(nombres) IS NULL OR TRIM(nombres) = '')\s
                              AND (TRIM(primer_apellido) IS NULL OR TRIM(primer_apellido) = '')\s
                              AND (TRIM(segundo_apellido) IS NULL OR TRIM(segundo_apellido) = '')
                         THEN CONCAT(TRIM(moral.razon_social), ' ', regimenes_societario.clave)
                         ELSE TRIM(CONCAT(
                             IFNULL(TRIM(nombre), ''), " ",
                             IFNULL(TRIM(nombres), ''), " ",
                             IFNULL(TRIM(primer_apellido), ''), " ",
                             IFNULL(TRIM(segundo_apellido), '')
                         ))
                     END AS nombre_razon,
                     personas.id_persona,
                     personas.nombre_comercial,
                     personas.tipo,
                     rfc,
                     grupos_empresas.id_grupo,
                     grupos.nombre_grupo,
                     empresas.estatus
                     
                 FROM
                     empresas
                     LEFT JOIN grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                     LEFT JOIN clientes ON clientes.id_cliente = empresas.id_cliente
                     LEFT JOIN grupos ON grupos_empresas.id_grupo = grupos.id_grupo
                     LEFT JOIN personas ON empresas.id_persona = personas.id_persona
                     LEFT JOIN fisica ON fisica.id_persona = personas.id_persona
                     LEFT JOIN moral ON moral.id_persona = personas.id_persona
                     LEFT JOIN regimenes_societario ON moral.id_regimen_societario = regimenes_societario.id_regimen_societario
                 WHERE 
                     CLIENTES.id_cliente = :idCliente
             ) AS subquery
             WHERE estatus = :estatus
             AND (nombre_razon LIKE CONCAT('%', :nombre, '%'))
             AND (IFNULL(nombre_comercial,'') LIKE CONCAT('%',:nombreComercial, '%'))
             AND (rfc LIKE CONCAT('%',:rfc, '%'))
             AND (IFNULL(nombre_grupo,'') LIKE CONCAT('%',:nombreGrupo, '%'))
             ORDER BY nombre_razon ASC
    """, nativeQuery = true)
    Page<Map<String, Object>> buscarEmpresas(
            @Param("nombre") String nombre,
            @Param("nombreComercial") String nombreComercial,
            @Param("rfc") String rfc,
            @Param("nombreGrupo") String nombreGrupo,
            @Param("idCliente") Long idCliente,
            @Param("estatus") int estatus,
            Pageable pageable
    );

    @Transactional
    @Query( value = """ 
            SELECT *
            FROM (
                SELECT
                    empresas.id_empresa,
                    personas.tipo,
                    nombre,
                    nombres,
                    primer_apellido,
                    segundo_apellido,
                    CONCAT(TRIM(moral.razon_social), ' ', regimenes_societario.clave) AS razon_regimen,
                    IFNULL(fisica.id_fisica, moral.id_moral) AS idTipo,
                    personas.nombre_comercial,  
                    rfc,
                    grupos.nombre_grupo,
                    empresas.fecha_operacion,
                    empresas.fecha_uso,
                    GROUP_CONCAT(DISTINCT regimenes_fiscales.id_tipo_regimen) AS id_tipo_regimen,
                    domicilios.calle,
                    domicilios.no_exterior,
                    IFNULL(domicilios.no_interior, '') AS no_interior,
                    IFNULL(domicilios.entre_entre, '') AS entre_entre,
                    domicilios.colonia_fraccionamiento,
                    domicilios.cp,
                    domicilios.ciudad_poblacion_comunidad,
                    domicilios.municipio_delegacion,
                    domicilios.estado,
                    domicilios.pais,
                    IFNULL(domicilios.referencia, '') AS referencia,
                    clientes.nombre_cliente,
                    clientes.persona_encargada,
                    clientes.correo_electronico
                FROM
                    fch_luca_general.empresas
                    LEFT JOIN grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                    LEFT JOIN grupos ON grupos_empresas.id_grupo = grupos.id_grupo
                    LEFT JOIN personas ON empresas.id_persona = personas.id_persona
                    LEFT JOIN fisica ON fisica.id_persona = personas.id_persona
                    LEFT JOIN moral ON moral.id_persona = personas.id_persona
                    LEFT JOIN regimenes_societario ON moral.id_regimen_societario = regimenes_societario.id_regimen_societario
                    LEFT JOIN regimenes_fiscales ON regimenes_fiscales.id_persona = personas.id_persona
                    LEFT JOIN domicilios ON empresas.id_empresa = domicilios.id_empresa
                    LEFT JOIN clientes ON empresas.id_cliente = clientes.id_cliente
                WHERE empresas.id_cliente = :idCliente
                GROUP BY empresas.id_empresa, personas.tipo, nombre, nombres, primer_apellido, segundo_apellido,
                    moral.razon_social, regimenes_societario.clave, fisica.id_fisica, moral.id_moral,
                    personas.nombre_comercial, rfc, grupos.nombre_grupo, empresas.fecha_operacion, empresas.fecha_uso,
                    domicilios.calle, domicilios.no_exterior, domicilios.no_interior, domicilios.entre_entre,
                    domicilios.colonia_fraccionamiento, domicilios.cp, domicilios.ciudad_poblacion_comunidad,
                    domicilios.municipio_delegacion, domicilios.estado, domicilios.pais, domicilios.referencia,
                    clientes.nombre_cliente, clientes.persona_encargada, clientes.correo_electronico
            ) AS subquery
           
            """, nativeQuery = true)
    List<Map<String, Object>> formatoExportar (@Param ("idCliente") Long idCliente);

    @Query ( value = """
            SELECT
                CASE
                    WHEN (SELECT COUNT(*)
                          FROM empresas em
                          WHERE em.url = CONCAT('fch_luca_',:rfc)) = 1
                    THEN (SELECT COUNT(*)+1
                          FROM empresas p
                          WHERE p.url LIKE CONCAT('fch_luca_', :rfc, '-%'))
                    ELSE 0
                END AS c;
            """, nativeQuery = true)
    int repetidos(@Param ("rfc") String rfc );
}
