package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Sucursal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface SucursalRepository extends JpaRepository<Sucursal, Long> {

    /**
     * Comprueba por medio del nombre que no exista ya una Sucursal con el mismo.
     * @param nombre Cadena que contiene el nombre a validar.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE
            	WHEN COUNT(*) > 0
            		THEN 3
                    ELSE 0
                    END
            	FROM sucursales
                WHERE nombre_sucursal = :nombre
            """, nativeQuery = true)
    int existsPorNombre(String nombre);
}