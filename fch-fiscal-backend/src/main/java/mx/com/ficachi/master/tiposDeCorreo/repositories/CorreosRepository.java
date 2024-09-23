package mx.com.ficachi.master.tiposDeCorreo.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeCorreo.models.entities.Correos;
import java.util.List;


@Repository
public interface CorreosRepository extends JpaRepository<Correos, Integer> {
    
    List<Correos> findByIdTipoCorreo(Long idTipoCorreo);
}
