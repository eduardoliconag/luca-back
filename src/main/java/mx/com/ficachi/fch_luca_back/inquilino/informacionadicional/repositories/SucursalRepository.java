package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Sucursal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    /**
     * Consulta la tabla de sucursales en busqueda de coincidencias.
     * @param fNombre Filtro Nombre.
     * @param fCodigo Filtro Codigo Postal.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT * FROM sucursales WHERE nombre_sucursal LIKE CONCAT('%', :fNombre, '%') AND
            codigo_postal LIKE CONCAT('%', :fCodigo, '%')
            ORDER BY nombre_sucursal
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerSucursales(String fNombre, String fCodigo, Pageable pageable);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT nombre_sucursal FROM sucursales
            ORDER BY nombre_sucursal
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerSucursalesSinPaginacion();


    /**
     * Extrae una Sucursal por medio de su id.
     * @param idSucursal Identificador de la sucursal.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM sucursales WHERE id_sucursal = :idSucursal
            """,nativeQuery = true )
    Optional<Sucursal> findPorIdSucursal(Long idSucursal);

    /**
     * Eliminar sucursal por medio de su id.
     * @param id Identificador de la sucursal.
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE FROM sucursales WHERE id_sucursal = :id", nativeQuery = true)
    void eliminarSucursalPorId(Long id);
}