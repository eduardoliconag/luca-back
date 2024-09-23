package mx.com.ficachi.master.tiposDeDomicilio.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeDomicilio.models.entities.Domicilios;
import java.util.List;


@Repository
public interface DomiciliosRepository extends JpaRepository<Domicilios, Long> {

    List<Domicilios> findByIdTipoDomicilio(Long idTipoDomicilio);
    
}
