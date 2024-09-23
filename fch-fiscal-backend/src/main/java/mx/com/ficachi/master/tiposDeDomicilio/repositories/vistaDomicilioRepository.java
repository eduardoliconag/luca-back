package mx.com.ficachi.master.tiposDeDomicilio.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeDomicilio.models.entities.conteoDomicilio;

@Repository
public interface vistaDomicilioRepository extends JpaRepository<conteoDomicilio, Long> {
    
    @Query(value = "SELECT * FROM VistaConteoDomicilios", nativeQuery = true) // Selección desde una vista
    List<conteoDomicilio> vistaConteo();

    @Query(value = "SELECT * FROM VistaConteoDomicilios", nativeQuery = true)
    Page<conteoDomicilio> vistaConteoPage(Pageable pageable);

    List<conteoDomicilio> findByNombreTipoContaining(String title);

    @Query(value = "SELECT * FROM vistaConteoDomicilios d WHERE d.nombre_tipo LIKE %:title%", nativeQuery = true)
    Page<conteoDomicilio> findByNombreTipo(String title, Pageable pageable);
}
