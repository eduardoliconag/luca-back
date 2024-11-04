package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CentroDeCosto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface CentroDeCostoRepository extends JpaRepository <CentroDeCosto,Long> {
    @Query(value = """
            SELECT * FROM centros_de_costos
            """, nativeQuery = true)
    List<Map<String,Object>> obtenerCentroCosto();
}
