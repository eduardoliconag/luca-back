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

    /**
     * Extraer un regimen societario por medio de su clave.
     * @param clave Cadena que se compara con las claves de la BD.
     * @return
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.regimenes_societario WHERE clave = :clave
            """,nativeQuery = true )
    RegimenSocietario findPorClave(String clave);

    /**
     * Nos retorna el número de coincidencias con la clave dada.
     * @param clave Clave a comparar.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.regimenes_societario WHERE clave = :clave
            """,nativeQuery = true )
    int existsPorClave (String clave);

    /**
     * Nos retorna el número de coincidencias con el identificador dado.
     * @param idRegimenSocietario Identificador a comparar.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.regimenes_societario WHERE id_regimen_societario = :idRegimenSocietario
            """,nativeQuery = true )
    int existsPorIdRegimenSocietario (Long idRegimenSocietario);

    /**
     * Extraemos una lista de regimenes societarios que cumplan con el filtro.
     * @param clave Cadena para filtrar por clave.
     */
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

    /**
     * Obtenemos el nombre de un regimen societario por medio de su id.
     * @param id Identificador del regimen societario.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT nombre_regimen_societario FROM fch_luca_general.regimenes_societario WHERE 
            id_regimen_societario = :id
            """,nativeQuery = true )
    String findNombrePorId(Long id);

    /**
     * Obtenemos un regimen societario por medio de su id.
     * @param id Identificador del regimen societario.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.regimenes_societario WHERE id_regimen_societario = :id
            """,nativeQuery = true )
    RegimenSocietario findPorId(Long id);

}