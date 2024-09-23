package mx.com.ficachi.inquilino.repositories.balanzaDeComprobacion;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.Balanza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BalanzaRepository extends JpaRepository<Balanza, Integer> {

}
