package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenSocietario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface RegimenSocietarioRepository extends JpaRepository<RegimenSocietario, Long> {

    public RegimenSocietario findByClave(String clave);

    boolean existsByClave (String clave);

    boolean existsByIdRegimenSocietario (Long idRegimenSocietario);

    @Query ( value = """
            SELECT
                id_regimen_societario, nombre_regimen_societario, clave
            FROM
                regimenes_societario
                WHERE clave COLLATE utf8mb4_general_ci LIKE CONCAT('%',:clave,'%')
                ORDER BY clave;
            """, nativeQuery = true )
    Page<Map<String, Object>> obtenerRegimenSocietario (@Param ("clave") String clave, Pageable pageable);
}
