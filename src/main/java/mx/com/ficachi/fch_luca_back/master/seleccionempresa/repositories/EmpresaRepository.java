package mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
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
public interface EmpresaRepository extends JpaRepository <Empresa, Long> {

    /**
     * Nos ayuda a buscar un objeto empresa por medio de su identificador.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.empresas WHERE id_empresa = :idEmpresa
            """,nativeQuery = true )
    Optional<Empresa> findPorIdEmpresa (Long idEmpresa );

    /**
     * Devuelve una lista paginada con todas las empresas activas que coincidan con el filtro.
     * @param filtro Cadena para filtrar los resultados.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT e.url, CASE
                WHEN f.id_fisica IS NOT NULL
                    THEN CONCAT_WS(' ', f.nombre, f.nombres, f.primer_apellido, f.segundo_apellido)
                    ELSE m.razon_social
                END AS nombre_empresa
            FROM
                fch_luca_general.empresas e
                LEFT JOIN fch_luca_general.moral m ON m.id_persona = e.id_persona
                LEFT JOIN fch_luca_general.fisica f ON f.id_persona = e.id_persona
            WHERE e.estatus = 1 AND CASE
                WHEN f.id_fisica IS NOT NULL
                    THEN CONCAT_WS('', f.nombre, f.nombres, f.primer_apellido, f.segundo_apellido) LIKE 
                    CONCAT('%', :filtro, '%')
                    ELSE m.razon_social LIKE CONCAT('%', :filtro, '%')
                END
            ORDER BY nombre_empresa
            """,nativeQuery = true )
    Page<Map<String, Object>> obtenerEmpresasSNValidar(@Param( "filtro" ) String filtro, Pageable pageable);

    /**
     * Extrae todas las empresas que estén relacionadas al identificador del usuario y además coincidan con el filtro,
     *  del mismo modo solo retorna empresas activas.
     * @param filtro Cadena para filtrar el resultado.
     * @param id Identificador del usuario que quiere obtener sus empresas.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT e.url, CASE
                    WHEN f.id_fisica IS NOT NULL
                        THEN CONCAT_WS(' ', f.nombre, f.nombres, f.primer_apellido, f.segundo_apellido)
                        ELSE m.razon_social
                    END AS nombre_empresa
                FROM
                    fch_luca_general.usuarios_empresas uE
                    LEFT JOIN fch_luca_general.empresas e ON e.id_empresa = uE.id_empresa
                    LEFT JOIN fch_luca_general.usuario_general uG ON uG.id_usuario_general = uE.id_usuario_general
                    LEFT JOIN fch_luca_general.moral m ON m.id_persona = e.id_persona
                    LEFT JOIN fch_luca_general.fisica f ON f.id_persona = e.id_persona
                WHERE e.estatus = 1 AND uE.id_usuario_general = :id
                    AND CASE
                        WHEN f.id_fisica IS NOT NULL
                            THEN CONCAT_WS('', f.nombre, f.nombres, f.primer_apellido, f.segundo_apellido) LIKE 
                            CONCAT('%', :filtro, '%')
                            ELSE m.razon_social LIKE CONCAT('%', :filtro, '%')
                        END
                ORDER BY nombre_empresa
            """,nativeQuery = true )
    Page<Map<String, Object>> obtenerEmpresasValidar(@Param( "filtro" ) String filtro, @Param( "id" ) Long id,
                                                     Pageable pageable);

    /**
     * Nos ayuda a buscar un objeto empresa por medio de su url.
     */
    @Transactional
    @Query (value = """
            SELECT id_empresa FROM fch_luca_general.empresas WHERE empresas.url= :url
            """, nativeQuery = true)
    public Long obtenerEmpresaPorUrl (@Param ("url")String url);

    /**
     * Nos ayuda a buscar el idCliente de un usuario general por medio de su correo.
     */
    @Transactional ( readOnly = true )
    @Query (value = """
            SELECT id_cliente FROM fch_luca_general.usuario_general WHERE correo LIKE :correo;
           """, nativeQuery = true)
    Long obtenerIdClientePorCorreo(@Param( "correo" ) String correo);

    /**
     * Nos ayuda a buscar una empresa por medio de su url.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.empresas WHERE url = :nombre
            """,nativeQuery = true )
    Optional<Empresa> findPorUrl (String nombre);

    @Transactional (readOnly = true)
    @Query (value = """

        SELECT
            empresas.id_empresa,
            empresas.url,
            empresas.fecha_operacion,
            empresas.fecha_uso,
            empresas.correo_electronico,
            empresas.persona_encargada,
            empresas.zona_horaria,
            fisica.nombre,
            fisica.nombres,
            fisica.primer_apellido,
            fisica.segundo_apellido,
            grupos_empresas.id_grupo_empresa,
            grupos_empresas.id_grupo,
            grupos.nombre_grupo,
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
            GROUP_CONCAT(concat_ws('-', tipos_regimenes.regimen_fiscal, tipos_regimenes.nombre_tipo)) AS regimen_fiscal,
            GROUP_CONCAT(regimenes_fiscales.id_tipo_regimen) AS id_tipo_regimen,
            IFNULL(GROUP_CONCAT( DISTINCT usuarios_empresas.id_usuario_general), '') AS id_usuario_general
        FROM
            fch_luca_general.empresas
                LEFT JOIN
            fch_luca_general.personas ON empresas.id_persona = personas.id_persona
                LEFT JOIN
            fch_luca_general.fisica ON personas.id_persona = fisica.id_persona
                LEFT JOIN
            fch_luca_general.grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
				LEFT JOIN
            fch_luca_general.grupos ON grupos_empresas.id_grupo= grupos.id_grupo
                LEFT JOIN
            fch_luca_general.regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
                LEFT JOIN
            fch_luca_general.usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
                LEFT JOIN
            fch_luca_general.clientes ON clientes.id_cliente = empresas.id_cliente
                LEFT JOIN
            fch_luca_general.domicilios ON domicilios.id_empresa = empresas.id_empresa
                LEFT JOIN
            fch_luca_general.tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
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
                empresas.correo_electronico,
                empresas.persona_encargada,
                empresas.zona_horaria,
                clientes.id_cliente,
                clientes.nombre_cliente,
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
                empresas.url,
                empresas.fecha_operacion,
                empresas.fecha_uso,
                empresas.correo_electronico,
                empresas.persona_encargada,
                empresas.zona_horaria,
                empresas.certificado_digital,
                empresas.clave_privada,
                moral.id_moral,
                moral.id_persona,
                moral.id_regimen_societario,
                moral.razon_social,
                regimenes_societario.clave,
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
                fch_luca_general.empresas
                    LEFT JOIN
                fch_luca_general.personas ON empresas.id_persona = personas.id_persona
                    LEFT JOIN
                fch_luca_general.moral ON personas.id_persona = moral.id_persona
                    LEFT JOIN
                fch_luca_general.grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                    LEFT JOIN
                fch_luca_general.regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
                    LEFT JOIN
                fch_luca_general.usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
                    LEFT JOIN
                fch_luca_general.clientes ON clientes.id_cliente = empresas.id_cliente
                    LEFT JOIN
                fch_luca_general.domicilios ON domicilios.id_empresa = empresas.id_empresa
                    LEFT JOIN
                fch_luca_general.regimenes_societario ON regimenes_societario.id_regimen_societario = moral.id_regimen_societario
                    LEFT JOIN
                fch_luca_general.tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
                WHERE empresas.id_empresa = :idEmpresa
                GROUP BY
                    empresas.id_empresa,
                    empresas.url,
                    moral.id_moral,
                    moral.id_persona,
                    moral.id_regimen_societario,
                    moral.razon_social,
                    regimenes_societario.clave,
                    regimenes_fiscales.id_tipo_regimen,
                    tipos_regimenes.nombre_tipo,
                    grupos_empresas.id_grupo_empresa,
                    grupos_empresas.id_grupo,
                    empresas.fecha_operacion,
                    empresas.fecha_uso,
                    empresas.correo_electronico,
                    empresas.persona_encargada,
                    empresas.zona_horaria,
                    clientes.id_cliente,
                    clientes.nombre_cliente,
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
                empresas.correo_electronico,
                empresas.persona_encargada,
                fisica.id_fisica,
                fisica.nombre,
                fisica.nombres,
                fisica.primer_apellido,
                fisica.segundo_apellido,
                grupos_empresas.id_grupo_empresa,
                grupos_empresas.id_grupo,
                grupos_empresas.id_empresa AS id_empresa_grupo_empresa,
                DATE_FORMAT(empresas.fecha_operacion, '%Y-%m-%d') AS fecha_operacion,
                DATE_FORMAT(empresas.fecha_uso, '%Y-%m-%d') AS fecha_uso,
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
                personas.tipo AS tipo_persona,
                personas.rfc,
                personas.id_persona,
                personas.nombre_comercial
            FROM
                fch_luca_general.empresas
                LEFT JOIN
                    fch_luca_general.personas ON empresas.id_persona = personas.id_persona
                LEFT JOIN
                    fch_luca_general.fisica ON personas.id_persona = fisica.id_persona
                LEFT JOIN
                    fch_luca_general.grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                LEFT JOIN
                    fch_luca_general.regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
                LEFT JOIN
                    fch_luca_general.usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
                LEFT JOIN
                    fch_luca_general.clientes ON clientes.id_cliente = empresas.id_cliente
                LEFT JOIN
                    fch_luca_general.domicilios ON domicilios.id_empresa = empresas.id_empresa
                LEFT JOIN
                    fch_luca_general.tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
            WHERE
                empresas.id_empresa = :idEmpresa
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
                empresas.correo_electronico,
                empresas.persona_encargada,
                fisica.id_fisica,
                fisica.nombre,
                fisica.nombres,
                fisica.primer_apellido,
                fisica.segundo_apellido,
                clientes.id_cliente,
                clientes.nombre_cliente,
                clientes.estatus,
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
                domicilios.referencia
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
                        empresas.correo_electronico,
                        empresas.persona_encargada,
                        moral.id_moral,
                        moral.id_persona,
                        moral.id_regimen_societario,
                        moral.razon_social,
                        regimenes_societario.clave,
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
                        personas.tipo AS tipo_persona,
                        personas.rfc,
                        personas.id_persona,
                        personas.nombre_comercial
                    FROM
                        fch_luca_general.empresas
                            LEFT JOIN
                        fch_luca_general.personas ON empresas.id_persona = personas.id_persona
                            LEFT JOIN
                        fch_luca_general.moral ON personas.id_persona = moral.id_persona
                            LEFT JOIN
                        fch_luca_general.grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                            LEFT JOIN
                        fch_luca_general.regimenes_fiscales ON regimenes_fiscales.id_persona = empresas.id_persona
                            LEFT JOIN
                        fch_luca_general.usuarios_empresas ON usuarios_empresas.id_empresa = empresas.id_empresa
                            LEFT JOIN
                        fch_luca_general.clientes ON clientes.id_cliente = empresas.id_cliente
                            LEFT JOIN
                        fch_luca_general.domicilios ON domicilios.id_empresa = empresas.id_empresa
                            LEFT JOIN
                        fch_luca_general.regimenes_societario ON regimenes_societario.id_regimen_societario = moral.id_regimen_societario
                            LEFT JOIN
                        fch_luca_general.tipos_regimenes ON tipos_regimenes.id_tipo_regimen = regimenes_fiscales.id_tipo_regimen
                        WHERE empresas.id_empresa = :idEmpresa
                        GROUP BY
                            empresas.id_empresa,
                            empresas.ejercicio_activo,
                            empresas.url,
                            empresas.ejercicio_activo,
                            empresas.periodo_activo,
                            empresas.correo_electronico,
                            empresas.persona_encargada,
                            moral.id_moral,
                            moral.id_persona,
                            moral.id_regimen_societario,
                            moral.razon_social,
                            regimenes_societario.clave,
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

    /**
     * Extraemos todas las empresas que cumplan con los siguientes filtros.
     * @param nombre Nombre de la empresa.
     * @param nombreComercial Nombre comercial de la empresa.
     * @param rfc RFC de la empresa.
     * @param nombreGrupo Nombre del grupo de la empresa.
     * @param estatus Estatus de la empresa.
     */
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
                     fch_luca_general.empresas
                     LEFT JOIN fch_luca_general.grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                     LEFT JOIN fch_luca_general.clientes ON clientes.id_cliente = empresas.id_cliente
                     LEFT JOIN fch_luca_general.grupos ON grupos_empresas.id_grupo = grupos.id_grupo
                     LEFT JOIN fch_luca_general.personas ON empresas.id_persona = personas.id_persona
                     LEFT JOIN fch_luca_general.fisica ON fisica.id_persona = personas.id_persona
                     LEFT JOIN fch_luca_general.moral ON moral.id_persona = personas.id_persona
                     LEFT JOIN fch_luca_general.regimenes_societario ON moral.id_regimen_societario = regimenes_societario.id_regimen_societario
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
                    moral.razon_social,
                    regimenes_societario.clave as regimen_societario,
                    IFNULL(fisica.id_fisica, moral.id_moral) AS idTipo,
                    personas.nombre_comercial,
                    rfc,
                    grupos.nombre_grupo,
                    empresas.fecha_operacion,
                    empresas.fecha_uso,
                    empresas.persona_encargada,
                    empresas.correo_electronico,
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
                    clientes.nombre_cliente
                FROM
                    fch_luca_general.empresas
                    LEFT JOIN fch_luca_general.grupos_empresas ON grupos_empresas.id_empresa = empresas.id_empresa
                    LEFT JOIN fch_luca_general.grupos ON grupos_empresas.id_grupo = grupos.id_grupo
                    LEFT JOIN fch_luca_general.personas ON empresas.id_persona = personas.id_persona
                    LEFT JOIN fch_luca_general.fisica ON fisica.id_persona = personas.id_persona
                    LEFT JOIN fch_luca_general.moral ON moral.id_persona = personas.id_persona
                    LEFT JOIN fch_luca_general.regimenes_societario ON moral.id_regimen_societario = regimenes_societario.id_regimen_societario
                    LEFT JOIN fch_luca_general.regimenes_fiscales ON regimenes_fiscales.id_persona = personas.id_persona
                    LEFT JOIN fch_luca_general.domicilios ON empresas.id_empresa = domicilios.id_empresa
                    LEFT JOIN fch_luca_general.clientes ON empresas.id_cliente = clientes.id_cliente
                GROUP BY empresas.id_empresa, personas.tipo, nombre, nombres, primer_apellido, segundo_apellido,
                    moral.razon_social, regimenes_societario.clave, fisica.id_fisica, moral.id_moral,
                    personas.nombre_comercial, rfc, grupos.nombre_grupo, empresas.fecha_operacion, empresas.fecha_uso,
                    domicilios.calle, domicilios.no_exterior, domicilios.no_interior, domicilios.entre_entre,
                    domicilios.colonia_fraccionamiento, domicilios.cp, domicilios.ciudad_poblacion_comunidad,
                    domicilios.municipio_delegacion, domicilios.estado, domicilios.pais, domicilios.referencia,
                    clientes.nombre_cliente, empresas.persona_encargada, empresas.correo_electronico
            ) AS subquery
           
            """, nativeQuery = true)
    List<Map<String, Object>> formatoExportar();

    @Query ( value = """
            SELECT
                CASE
                    WHEN (SELECT COUNT(*)
                          FROM fch_luca_general.empresas em
                          WHERE em.url = CONCAT('fch_luca_',:rfc)) = 1
                    THEN (SELECT COUNT(*)+1
                          FROM fch_luca_general.empresas p
                          WHERE p.url LIKE CONCAT('fch_luca_', :rfc, '-%'))
                    ELSE 0
                END AS c;
            """, nativeQuery = true)
    int repetidos(@Param ("rfc") String rfc );

    /**
     * Extraemos la ruta de la llave que está relacionada con rfc dado.
     */
    @Transactional ( readOnly = true )
    @Query (value = """
            SELECT IF(clave_privada IS NOT NULL, CONCAT(clave_privada, :rfc, '.key'), '') AS llave
             FROM fch_luca_general.empresas
             WHERE url = CONCAT('fch_luca_', :rfc);
           """, nativeQuery = true)
    String obtenerRutaLlave(@Param ("rfc") String rfc);

    @Transactional ( readOnly = true )
    @Query (value = """
            SELECT clave_privada AS llave
             FROM fch_luca_general.empresas
             WHERE id_empresa = :idEmpresa
           """, nativeQuery = true)
    String obtenerRutaLlavePorId(@Param("idEmpresa") Long idEmpresa);

    /**
     * Extraemos la ruta del certificado que está relacionada con rfc dado.
     */
    @Transactional ( readOnly = true )
    @Query (value = """
            SELECT IF(certificado_digital IS NOT NULL, CONCAT(certificado_digital, :rfc, '.cer'), '') AS certificado
             FROM fch_luca_general.empresas
             WHERE url = CONCAT('fch_luca_', :rfc);
           """, nativeQuery = true)
    String obtenerRutaCertificado(@Param ("rfc") String rfc);

    @Transactional ( readOnly = true )
    @Query (value = """
            SELECT certificado_digital AS certificado
             FROM fch_luca_general.empresas
             WHERE id_empresa = :idEmpresa
           """, nativeQuery = true)
    String obtenerRutaCertificadoPorId(@Param("idEmpresa") Long idEmpresa);


    /**
     * Seteamos la ubicación de las credenciales del SAT asociadas al tenant actual.
     * @param rtCert Ubicación del archivo .cer.
     * @param rtLlave Ubicación del archivo .key.
     * @param tenantActual Tenant del propietario de las credenciales.
     */
    @Modifying
    @Transactional
    @Query ( value = """
            UPDATE fch_luca_general.empresas SET certificado_digital = :rtCert, clave_privada = :rtLlave
            WHERE url = :tenantActual;
            """, nativeQuery = true)
    void asignarRutaDeCredenciales(@Param ("rtCert") String rtCert, @Param ("rtLlave") String rtLlave,
                                @Param ("tenantActual") String tenantActual);

    /**
     * Comprueba la existencia del correo por medio de un filtro.
     * @param correoElectronico Filtro para correo_electronico.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.empresas WHERE correo_electronico = :correoElectronico
            """, nativeQuery = true )
    int existsPorCorreoElectronico(String correoElectronico);

    /**
     * Obtenemos la Zona Horaria que seleccionó la empresa.
     * @param tenantActual BD a la que está conectado el usuario actual.
     * @param zonaDefault Zona Horaria default que se usa en caso de que sea null el valor encontrado.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT IFNULL(zona_horaria, :zonaDefault) FROM fch_luca_general.empresas WHERE url = :tenantActual;
            """, nativeQuery = true )
    String obtenerZonaHoraria(@Param ("tenantActual") String tenantActual, @Param ("zonaDefault") String zonaDefault);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT * FROM (
            SELECT empresas.id_empresa,
            CASE
                WHEN (TRIM(nombre) IS NULL OR TRIM(nombre) = '')
                 AND (TRIM(nombres) IS NULL OR TRIM(nombres) = '')
                 AND (TRIM(primer_apellido) IS NULL OR TRIM(primer_apellido) = '')
                 AND (TRIM(segundo_apellido) IS NULL OR TRIM(segundo_apellido) = '')
                THEN CONCAT(TRIM(moral.razon_social), ' ', regimenes_societario.clave)
                ELSE TRIM(CONCAT(
                    IFNULL(TRIM(nombre), ''), ' ',
                    IFNULL(TRIM(nombres), ''), ' ',
                    IFNULL(TRIM(primer_apellido), ''), ' ',
                    IFNULL(TRIM(segundo_apellido), '')
                ))
            END AS nombre_razon
            FROM fch_luca_general.empresas
            LEFT JOIN fch_luca_general.personas ON empresas.id_persona = personas.id_persona
            LEFT JOIN fch_luca_general.fisica ON fisica.id_persona = personas.id_persona
            LEFT JOIN fch_luca_general.moral ON moral.id_persona = personas.id_persona
            LEFT JOIN fch_luca_general.regimenes_societario ON moral.id_regimen_societario = regimenes_societario.id_regimen_societario
        ) AS subquery
        WHERE (:nombreRazon IS NULL OR nombre_razon LIKE CONCAT('%', :nombreRazon, '%'))
        """,
            countQuery = """
        SELECT COUNT(*) FROM (
            SELECT
            CASE
                WHEN (TRIM(nombre) IS NULL OR TRIM(nombre) = '')
                 AND (TRIM(nombres) IS NULL OR TRIM(nombres) = '')
                 AND (TRIM(primer_apellido) IS NULL OR TRIM(primer_apellido) = '')
                 AND (TRIM(segundo_apellido) IS NULL OR TRIM(segundo_apellido) = '')
                THEN CONCAT(TRIM(moral.razon_social), ' ', regimenes_societario.clave)
                ELSE TRIM(CONCAT(
                    IFNULL(TRIM(nombre), ''), ' ',
                    IFNULL(TRIM(nombres), ''), ' ',
                    IFNULL(TRIM(primer_apellido), ''), ' ',
                    IFNULL(TRIM(segundo_apellido), '')
                ))
            END AS nombre_razon
            FROM fch_luca_general.empresas
            LEFT JOIN fch_luca_general.personas ON empresas.id_persona = personas.id_persona
            LEFT JOIN fch_luca_general.fisica ON fisica.id_persona = personas.id_persona
            LEFT JOIN fch_luca_general.moral ON moral.id_persona = personas.id_persona
            LEFT JOIN fch_luca_general.regimenes_societario ON moral.id_regimen_societario = regimenes_societario.id_regimen_societario
        ) AS subquery
        WHERE (:nombreRazon IS NULL OR nombre_razon LIKE CONCAT('%', :nombreRazon, '%'))
        """,
            nativeQuery = true)
    Page<Map<String, Object>> empresasGestionUsuarios(@Param("nombreRazon") String nombreRazon, Pageable pageable);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT id_empresa FROM fch_luca_general.empresas
            """, nativeQuery = true)
    List<Long> getAllIdEmpresas();

    @Query(value = """
        SELECT id_empresa
        FROM fch_luca_general.empresas
        WHERE id_empresa NOT IN (:ids)
        """, nativeQuery = true)
    List<Long> obtenerEmpresasExcluyendo(@Param("ids") List<Long> ids);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT
                CASE
                    WHEN p.tipo = 'moral' THEN CONCAT(m.razon_social, ' ', rs.clave)
                    WHEN p.tipo = 'fisica' THEN COALESCE(CONCAT(f.nombre, ' ', COALESCE(f.nombres, ''), ' ', f.primer_apellido, ' ', COALESCE(f.segundo_apellido, '')), null)
                    ELSE NULL
                END AS nombre
            FROM fch_luca_general.empresas e
            JOIN fch_luca_general.personas p ON p.id_persona = e.id_persona
            LEFT JOIN fch_luca_general.moral m ON m.id_persona = e.id_persona
            LEFT JOIN fch_luca_general.fisica f ON f.id_persona = e.id_persona
            JOIN fch_luca_general.regimenes_societario rs ON rs.id_regimen_societario = m.id_regimen_societario
            WHERE e.url  = :url
            
            """, nativeQuery = true)
    String obtenerRazonSocialConRegimenSocietario(@Param("url") String url );

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT p.rfc  FROM fch_luca_general.empresas e
            join fch_luca_general.personas p ON e.id_persona = p.id_persona
            where e.id_empresa = :idEmpresa
            """, nativeQuery = true)
    String obtenerRfcPorId(Integer idEmpresa);
}