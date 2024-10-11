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
            SELECT
                nombre_grupo
            FROM
                grupos_empresas
                    INNER JOIN
                grupos ON grupos_empresas.id_grupo = grupos.id_grupo
            WHERE
                grupos_empresas.id_empresa = (SELECT
                        id_empresa
                    FROM
                        empresas
                    WHERE
                        empresas.id_cliente = :idCliente)
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerGrupo(@Param("idCliente") Long idCliente);
}
