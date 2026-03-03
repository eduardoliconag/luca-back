package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DatosPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DatosPagoRepository  extends JpaRepository<DatosPago, Long> {
}
