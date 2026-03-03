package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Repository
public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    /**
     * Verificamos por medio del nombre del grupo si ya existe.
     * @param nombreGrupo Cadena que funciona como filtro.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.grupos WHERE nombre_grupo = :nombreGrupo
            """,nativeQuery = true )
    int existsPorNombreGrupo(String nombreGrupo);

    /**
     * Verificamos por medio del ID del grupo si ya existe.
     * @param idGrupo Identificador que se usara como filtro.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
           SELECT COUNT(*) > 0 FROM fch_luca_general.grupos WHERE id_grupo = :idGrupo
           """,nativeQuery = true )
    int existsPorIdGrupo(Long idGrupo);

    /**
     * Extraemos un grupo por medio de su identificador.
     * @param idGrupo Identificador del grupo a extraer.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.grupos WHERE id_grupo = :idGrupo
            """,nativeQuery = true )
    Optional<Grupo> findPorIdGrupo(Long idGrupo);

    /**
     * Extraemos un grupo por medio de su nombre.
     * @param nombreGrupo Cadena que hará de nombre para extraerlo.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.grupos WHERE nombre_grupo = :nombreGrupo
            """,nativeQuery = true )
    Grupo findPorNombreGrupo(String nombreGrupo);

    /**
     * Extrae una lista de grupos que cumplan con los filtros asignados.
     * @param busqueda Cadena que se usa de filtro para los nombres de los grupos.
     * @param estatus Valor que sirve de filtro para los estatus de los grupos.
     */
    @Transactional (readOnly = true)
    @Query(
            value = """
    SELECT g.id_grupo,
           g.nombre_grupo,
           g.estatus,
           IF(EXISTS(
                SELECT 1
                FROM fch_luca_general.grupos_empresas ge
                WHERE ge.id_grupo = g.id_grupo
           ), 1, 0) AS en_uso
    FROM fch_luca_general.grupos g
    WHERE LOWER(g.nombre_grupo) LIKE CONCAT('%', LOWER(:busqueda), '%')
      AND g.estatus = :estatus
        order by g.nombre_grupo        
    """,
            countQuery = """
    SELECT COUNT(*)
    FROM fch_luca_general.grupos g
    WHERE LOWER(g.nombre_grupo) LIKE CONCAT('%', LOWER(:busqueda), '%')
      AND g.estatus = :estatus
        order by g.nombre_grupo
    """,
            nativeQuery = true
    )
    Page<Map<String,Object>> obtenerGrupo(@Param("busqueda") String busqueda,
                                          @Param("estatus") int estatus,
                                          Pageable pageable);

    /**
     * Permite asignarle a una empresa un grupo.
     * @param idGrupo Identificador del grupo que será asignado.
     * @param idEmpresa Identificador de la empresa a la que se le va asignar un grupo.
     */
    @Modifying
    @Transactional
    @Query (value = """
            INSERT INTO fch_luca_general.grupos_empresas (id_grupo, id_empresa) VALUES (:idGrupo, :idEmpresa)
            """, nativeQuery = true)
    void asignarGrupoEmpresa(@Param("idGrupo") Long idGrupo ,@Param("idEmpresa") Long idEmpresa);
}