package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesCheques;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallesChequesRepository extends JpaRepository<DetallesCheques, Long> {

}
