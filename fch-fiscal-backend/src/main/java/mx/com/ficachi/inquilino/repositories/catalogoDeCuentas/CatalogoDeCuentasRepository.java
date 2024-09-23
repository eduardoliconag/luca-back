package mx.com.ficachi.inquilino.repositories.catalogoDeCuentas;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.BalanzaDeComprobacion;
import mx.com.ficachi.inquilino.models.catalogoDeCuentas.CatalogoDeCuentas;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CatalogoDeCuentasRepository extends JpaRepository<CatalogoDeCuentas, Integer> {
    List<CatalogoDeCuentas> findAll();

    Page<CatalogoDeCuentas> findByCuentaContainingAndDescripcionContaining(
            String cuenta, String descripcion, Pageable pageable);

}
