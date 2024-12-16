package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Acentamiento;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente,Long> {

    public Cliente findByIdCliente(Long idCliente );

    public Cliente findByNombreCliente(String nombreCliente );

    /**
     * Comprueba la existencia del cliente por medio de un filtro.
     * @param nombreCliente Filtro para nombre_cliente.
     */
    @Transactional(readOnly = true)
    boolean existsByNombreCliente(String nombreCliente);

    /**
     * Comprueba la existencia del correo por medio de un filtro.
     * @param correoElectronico Filtro para nombre_cliente.
     */
    @Transactional(readOnly = true)
    boolean existsByCorreoElectronico(String correoElectronico);

    /**
     * Consulta para obtener los clientes de la BD con 2 parametros de filtro.
     * @param nombre Filtro para nombre_acentamiento, correo_electronico y persona_encargada.
     * @param estatus Filtro para estatus.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            
            SELECT *
            FROM clientes c
            WHERE CONCAT_WS(' ', c.nombre_cliente, c.correo_electronico, c.persona_encargada) LIKE 
            CONCAT('%', :nombre, '%') AND c.estatus = :estatus
            ORDER BY c.nombre_cliente
            """, nativeQuery = true)
    Page<Map<String, Object>> findByNombreClienteContainingAndEstatus(@Param("nombre")String nombre,
                                                                      @Param("estatus")int estatus,
                                                                      Pageable pageable);

}
