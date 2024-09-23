package mx.com.ficachi.master.tiposDeTelefono.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeTelefono.models.entities.conteoTelefono;

@Repository
public interface vistaTelefonoRepository extends JpaRepository<conteoTelefono, Long> {
    
    @Query(value = "SELECT * FROM VistaConteoTelefonos", nativeQuery = true) // Selección desde una vista
    List<conteoTelefono> vistaConteo();

    @Query(value = "SELECT * FROM VistaConteoTelefonos", nativeQuery = true) // Selección desde una vista
    Page<conteoTelefono> vistaConteoPage(Pageable pageable);

    List<conteoTelefono> findByNombreTipoContaining(String title);

    @Query(value = "SELECT * FROM vistaConteoTelefonos t WHERE t.nombre_tipo LIKE %:title%", nativeQuery = true)
    Page<conteoTelefono> findByNombreTipo(String title, Pageable pageable);

}
