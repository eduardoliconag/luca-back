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

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.grupos WHERE nombre_grupo = :nombreGrupo
            """,nativeQuery = true )
    int existsPorNombreGrupo(String nombreGrupo);

    @Transactional ( readOnly = true )
    @Query(value = """
           SELECT COUNT(*) > 0 FROM fch_luca_general.grupos WHERE id_grupo = :idGrupo
            """,nativeQuery = true )
    int existsPorIdGrupo(Long idGrupo);

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.grupos WHERE id_grupo = :idGrupo
            """,nativeQuery = true )
    Optional<Grupo> findPorIdGrupo(Long idGrupo);

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.grupos WHERE nombre_grupo = :nombreGrupo
            """,nativeQuery = true )
    Grupo findPorNombreGrupo(String nombreGrupo);

    @Transactional (readOnly = true)
    @Query(value = """
            SELECT *
               FROM fch_luca_general.grupos
               WHERE LOWER(nombre_grupo) COLLATE utf8mb4_general_ci LIKE CONCAT('%', LOWER(:busqueda), '%')
                AND estatus = :estatus
               ORDER BY nombre_grupo;
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerGrupo(@Param ("busqueda")String busqueda, @Param("estatus") int estatus,
                                           Pageable pageable);

    @Modifying
    @Transactional
    @Query (value = """
            INSERT INTO fch_luca_general.grupos_empresas (id_grupo, id_empresa) VALUES (:idGrupo, :idEmpresa)
            """, nativeQuery = true)
    public void asignarGrupoEmpresa(@Param("idGrupo") Long idGrupo ,@Param("idEmpresa") Long idempresa);
}