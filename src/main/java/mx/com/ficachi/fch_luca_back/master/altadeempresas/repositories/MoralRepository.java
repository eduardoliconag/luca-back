package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MoralRepository extends JpaRepository <Moral, Long > {

    Optional<Moral> findByIdMoral(Long idPersonaMoral);


    @Query (value = """
            SELECT COUNT(*) AS cuenta FROM moral WHERE razon_social COLLATE utf8mb4_general_ci LIKE :razonSocial
            """, nativeQuery = true)
    int existeRazonSocial (@Param("razonSocial") String razonSocial);

    @Query(value = """
        SELECT EXISTS (
            SELECT 1 FROM Moral 
            WHERE razon_social COLLATE utf8mb4_general_ci = TRIM(BOTH ' ' FROM :valor)
        )
    """, nativeQuery = true)
    Long existsByPropiedadIgnoreCaseAndAccent(@Param("valor") String valor);


}
