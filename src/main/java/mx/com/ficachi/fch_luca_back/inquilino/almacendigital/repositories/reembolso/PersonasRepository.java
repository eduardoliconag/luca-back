package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import io.lettuce.core.dynamic.annotation.Param;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Personas;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface PersonasRepository extends JpaRepository<Personas, Long> {

    @Transactional(readOnly = true)
    @Query(value = """
             SELECT COUNT(*) AS resultado FROM personas WHERE rfc = :rfc
            """, nativeQuery = true)
    int existsPorRfc(@Param("rfc") String rfc);

    @Transactional(readOnly = true)
    @Query(value = """
             SELECT * FROM personas WHERE IF(tipo = 'Fisica', nombre, razon_social) LIKE CONCAT('%', :filtro, '%') OR rfc = CONCAT('%', :filtro, '%')
            """, nativeQuery = true)
    Page<Personas> obtenerPersonasPorNombre(@Param("filtro") String filtro, Pageable pageable);
}
