package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface GrupoEmpresaRepository extends JpaRepository<Grupo, Long> {
    Grupo findByIdGrupo(Long id);
    int countByNombreGrupo(String nombreGrupo);
    @Query(value = """
            SELECT DISTINCT
                grupos.id_grupo, nombre_grupo, correo
            FROM
                grupos_empresas
                    INNER JOIN
                (SELECT\s
                    empresas.id_cliente, usuario_general.correo
                FROM
                    empresas
                INNER JOIN usuario_general ON empresas.id_cliente = usuario_general.id_cliente
                WHERE
                    correo = :correo ) AS tabla
                    INNER JOIN
                grupos ON grupos_empresas.id_grupo = grupos.id_grupo;
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerGrupo(@Param("correo") String correo);
}
