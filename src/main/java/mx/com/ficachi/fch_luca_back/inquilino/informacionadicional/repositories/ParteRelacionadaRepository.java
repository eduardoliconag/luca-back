package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.ParteRelacionada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Repository
public interface ParteRelacionadaRepository extends JpaRepository<ParteRelacionada, Long> {

    /**
     * Validamos cuantas partes relacionadas existen con el rfc recibido.
     * @param rfc Cadena que contiene un RFC a validar.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) FROM partes_relacionadas WHERE rfc = :rfc
            """,nativeQuery = true )
    int existsPorRFC(String rfc);

    /**
     * Validamos cuantas partes relacionadas existen con la razon social recibida.
     * @param rSocial Cadena que contiene la razon social a validar.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) FROM partes_relacionadas WHERE razon_social = :rSocial
            """,nativeQuery = true )
    int existsPorRS(String rSocial);

    /**
     * Obtenemos todas las partes relacioandas que coincidan con los filtros.
     * @param nombre Filtro para nombre.
     * @param rfc Filtro para rfc.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT
                id_parte_relacionada AS id,
                CASE
                    WHEN razon_social IS NOT NULL
                        THEN razon_social
                    ELSE CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido)
                END AS nombre,
                rfc
            FROM partes_relacionadas
            WHERE (
                    (razon_social IS NOT NULL AND razon_social LIKE CONCAT('%', :nombre, '%'))
                    OR (razon_social IS NULL AND CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido) 
                    LIKE CONCAT('%', :nombre, '%'))
                )
            AND rfc LIKE CONCAT('%', :rfc, '%')
            ORDER BY
               CASE
                   WHEN razon_social IS NOT NULL THEN razon_social
                   ELSE CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido)
               END
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerPartesRelacionadas(String nombre, String rfc, Pageable pageable);

    /**
     * Extrae una parte relacionada por medio de su id.
     * @param id Identificador de la parte relacionada.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM partes_relacionadas WHERE id_parte_relacionada = :id
            """,nativeQuery = true )
    Optional<ParteRelacionada> findPorId(Long id);

    /**
     * Eliminar una Parte Relacionada por medio de su id.
     * @param id Identificador de la Parte Relacionada.
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE FROM partes_relacionadas WHERE id_parte_relacionada = :id", nativeQuery = true)
    void eliminarParteRelacionadaPorId(Long id);
}