package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesXML;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallesXMLRepository extends JpaRepository<DetallesXML, Long> {



}