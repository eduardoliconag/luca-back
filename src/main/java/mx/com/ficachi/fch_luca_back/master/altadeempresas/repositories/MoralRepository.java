package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MoralRepository extends JpaRepository <Moral, Long > {

    public Integer findByIdMoral( Long idPersonaMoral);

    @Query (value = """
            SELECT COUNT(id_moral) AS cuenta FROM moral WHERE razon_social LIKE :razonSocial GROUP BY razon_social
            """, nativeQuery = true)
    int existeRazonSocial (@Param("razonSocial") String razonSocial);

}
