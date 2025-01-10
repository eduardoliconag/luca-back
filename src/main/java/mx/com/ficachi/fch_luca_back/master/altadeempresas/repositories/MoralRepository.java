package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface MoralRepository extends JpaRepository <Moral, Long > {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.moral WHERE id_moral = :idPersonaMoral
            """,nativeQuery = true )
    Optional<Moral> findPorIdMoral(Long idPersonaMoral);

    @Transactional( readOnly = true )
    @Query (value = """
            SELECT COUNT(*) AS cuenta FROM fch_luca_general.moral WHERE razon_social COLLATE utf8mb4_general_ci 
            LIKE :razonSocial
            """, nativeQuery = true)
    int existeRazonSocial (@Param("razonSocial") String razonSocial);

    @Transactional( readOnly = true )
    @Query(value = """
        SELECT EXISTS (
            SELECT 1 FROM fch_luca_general.Moral 
            WHERE razon_social COLLATE utf8mb4_general_ci = TRIM(BOTH ' ' FROM :valor)
        )
    """, nativeQuery = true)
    Long existsByPropiedadIgnoreCaseAndAccent(@Param("valor") String valor);


}
