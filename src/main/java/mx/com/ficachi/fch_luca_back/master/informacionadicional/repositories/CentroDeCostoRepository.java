package mx.com.ficachi.fch_luca_back.master.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.master.informacionadicional.entities.CentroDeCosto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CentroDeCostoRepository  extends JpaRepository<CentroDeCosto, Long > {
}