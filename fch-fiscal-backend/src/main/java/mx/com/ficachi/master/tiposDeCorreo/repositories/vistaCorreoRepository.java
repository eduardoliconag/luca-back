package mx.com.ficachi.master.tiposDeCorreo.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeCorreo.models.entities.conteoCorreo;

@Repository
public interface vistaCorreoRepository extends JpaRepository<conteoCorreo, Integer> {

    @Query(value = "SELECT * FROM VistaConteoCorreos", nativeQuery = true) // Selección desde una vista
    List<conteoCorreo> vistaConteo();

    @Query(value = "SELECT * FROM VistaConteoCorreos", nativeQuery = true)
    Page<conteoCorreo> vistaConteoPage(Pageable pageable);

    List<conteoCorreo> findByNombreTipoContaining(String name);

    @Query(value = "SELECT * FROM VistaConteoCorreos v WHERE v.nombre_tipo LIKE %:title%", nativeQuery = true)
    Page<conteoCorreo> findByNombre(@Param("title") String title, Pageable pageable);
    
}
