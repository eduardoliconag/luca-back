package mx.com.ficachi.inquilino.repositories.balanzaDeComprobacion;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.DetallesBalanzas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallesBalanzaRepository extends JpaRepository<DetallesBalanzas, Long> {
    @Modifying
    @Query("DELETE FROM DetallesBalanzas d WHERE d.periodoEjercicio = :periodoEjercicio")
    void deleteByPeriodoEjercicio(@Param("periodoEjercicio") Integer periodoEjercicio);

    @Query("SELECT COUNT(d) > 0 FROM DetallesBalanzas d WHERE d.periodoMes = :periodoMes")
    boolean existsByPeriodoMes(@Param("periodoMes") Integer periodoMes);

    @Modifying
    @Query("DELETE FROM DetallesBalanzas d WHERE d.periodoMes = :periodoMes")
    void deleteByPeriodoMes(@Param("periodoMes") Integer periodoMes);

}
