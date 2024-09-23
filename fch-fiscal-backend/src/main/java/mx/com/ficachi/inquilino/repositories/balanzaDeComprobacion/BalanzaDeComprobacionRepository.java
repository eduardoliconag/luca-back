package mx.com.ficachi.inquilino.repositories.balanzaDeComprobacion;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.BalanzaDeComprobacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BalanzaDeComprobacionRepository extends JpaRepository <BalanzaDeComprobacion, Integer>{

    List<BalanzaDeComprobacion> findAll();

    Page<BalanzaDeComprobacion> findByNoCuentaContainingAndDescripcionContaining(
            String noCuenta, String descripcion, Pageable pageable);
}