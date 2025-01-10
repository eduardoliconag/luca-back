package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenSocietario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface RegimenSocietarioRepository extends JpaRepository<RegimenSocietario, Long> {

    @Transactional( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.regimenes_societario WHERE clave = :clave
            """,nativeQuery = true )
    RegimenSocietario findPorClave(String clave);

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.regimenes_societario WHERE clave = :clave
            """,nativeQuery = true )
    int existsPorClave (String clave);

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.regimenes_societario WHERE id_regimen_societario = :idRegimenSocietario
            """,nativeQuery = true )
    int existsPorIdRegimenSocietario (Long idRegimenSocietario);

    @Transactional( readOnly = true )
    @Query ( value = """
            SELECT
                id_regimen_societario, nombre_regimen_societario, clave
            FROM
                fch_luca_general.regimenes_societario
                WHERE clave COLLATE utf8mb4_general_ci LIKE CONCAT('%',:clave,'%')
                ORDER BY clave;
            """, nativeQuery = true )
    Page<Map<String, Object>> obtenerRegimenSocietario (@Param ("clave") String clave, Pageable pageable);
}