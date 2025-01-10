package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface FisicaRepository extends JpaRepository <Fisica, Long> {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.fisica WHERE id_fisica = :idPersonaFisica
            """,nativeQuery = true )
    Optional<Fisica> findPorIdFisica(Long idPersonaFisica );

    @Transactional ( readOnly = true )
    @Query( value = """
            SELECT COUNT(CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido))
            FROM
                fch_luca_general.fisica
            WHERE
                CONCAT_WS(' ', nombre, nombres, primer_apellido, segundo_apellido) COLLATE utf8mb4_general_ci LIKE
			    CONCAT_WS(' ', :nombre, :nombres, :primerApellido, :segundoApellido);
			""", nativeQuery = true)
    int nombreExistente(@Param("nombre")String nombre, @Param("nombres")String nombres,
                            @Param("primerApellido")String primerApellido,
                            @Param("segundoApellido")String segundoApellido);

}
