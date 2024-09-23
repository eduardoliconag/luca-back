package mx.com.ficachi.master.tiposDeDomicilio.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeDomicilio.models.entities.TiposDomicilios;

@Repository
public interface TipoDomicilioRepository extends JpaRepository<TiposDomicilios, Long> {

    @SuppressWarnings("null")
    Optional<TiposDomicilios> findById(Long id);
    
    List<TiposDomicilios> findByNombreTipoContaining(String name);

    Boolean existsByNombreTipo(String nombre);

    @Query(value = "SELECT * FROM tipos_domicilios TB LEFT JOIN domicilios TA ON TB.id_tipo_domicilio = TA.id_tipo_domicilio WHERE TA.id_tipo_domicilio = :idTipo", nativeQuery = true)
    List<Object[]> isUsed(@Param("idTipo") int idTipo);
    
}
