package mx.com.ficachi.master.tiposDeTelefono.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeTelefono.models.entities.Telefonos;
import java.util.List;


@Repository
public interface TelefonoRepository extends JpaRepository<Telefonos, Long> {

    List<Telefonos> findByIdTipoTelefono(Long idTipoTelefono);
}
