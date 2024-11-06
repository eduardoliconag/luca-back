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
    boolean existsByNombreGrupo(String nombreGrupo);
    Optional<Grupo> findByIdGrupo(Long id);
    int countByNombreGrupo(String nombreGrupo);
    Grupo findByNombreGrupo(String nombreGrupo);

    @Transactional (readOnly = true)
    @Query(value = """
        SELECT DISTINCT
                 grupos.nombre_grupo
             FROM
                 usuario_general
                     INNER JOIN
                 empresas ON empresas.id_cliente = usuario_general.id_cliente
                     INNER JOIN
                 grupos_empresas ON empresas.id_empresa = grupos_empresas.id_empresa
                     INNER JOIN
                 grupos ON grupos_empresas.id_grupo = grupos.id_grupo
             WHERE
                 LOWER(usuario_general.correo)  LIKE LOWER(:correo)
                 AND LOWER(nombre_grupo) LIKE CONCAT('%',LOWER(:busqueda),'%')
                 AND grupos.estatus = 1;
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerGrupo(@Param("correo") String correo,String busqueda, Pageable pageable);

    @Modifying
    @Transactional
    @Query (value = """
            INSERT INTO grupos_empresas (id_grupo, id_empresa) VALUES (:idGrupo, :idEmpresa)
            """, nativeQuery = true)
    public void asignarGrupoEmpresa(@Param("idGrupo") Long idGrupo ,@Param("idEmpresa") Long idempresa);
}
