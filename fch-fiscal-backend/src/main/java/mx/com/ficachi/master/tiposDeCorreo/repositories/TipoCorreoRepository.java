package mx.com.ficachi.master.tiposDeCorreo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeCorreo.models.entities.TiposCorreos;

@Repository
public interface TipoCorreoRepository extends JpaRepository<TiposCorreos, Long> {

    @SuppressWarnings("null")
    Optional<TiposCorreos> findById(Long id);
    
    List<TiposCorreos> findByNombreTipoContaining(String name);
    
    Page<TiposCorreos> findByNombreTipoContaining(String title, Pageable pageable);

    List<TiposCorreos> findByNombreTipoContaining(String title, Sort sort);

    boolean existsByNombreTipo(String nombre);
    
    @Query(value = "SELECT id_correo FROM tipos_correos TB LEFT JOIN correos TA ON TB.id_tipo_correo = TA.id_tipo_correo WHERE TA.id_tipo_correo = :idTipo", nativeQuery = true)
    List<Object[]> isUsed(@Param("idTipo") Long idTipo);
}
