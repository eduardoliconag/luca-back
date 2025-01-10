package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.GrupoEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface GrupoEmpresaRepository extends JpaRepository<GrupoEmpresa,Long> {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.grupos_empresas WHERE id_empresa = :idEmpresa
            """,nativeQuery = true )
    public GrupoEmpresa findPorIdEmpresa(Long idEmpresa);

    /**
     * Con ayuda del idEmpresa podemos ubicar y eliminar la relación que tiene con un grupo.
     * @param idEmpresa Identificador de la empresa que tiene la relación.
     */
    @Transactional
    @Modifying
    @Query( value = """
            DELETE FROM fch_luca_general.grupos_empresas WHERE id_empresa = :idEmpresa;
            """, nativeQuery = true)
    public void deleteRelacion(@Param("idEmpresa")Long idEmpresa);
}
