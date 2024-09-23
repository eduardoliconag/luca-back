package mx.com.ficachi.master.tiposDeTelefono.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import mx.com.ficachi.master.tiposDeTelefono.models.entities.TiposTelefonos;

@Repository
public interface TipoTelefonoRepository extends JpaRepository<TiposTelefonos, Long>{
    
    @Query(value = 
            "SELECT tt.id_tipo_telefono, tt.id_cliente, tt.nombre_tipo, tt.tipo_fabrica, " + 
            "(SELECT count(*) FROM telefonos t WHERE t.id_tipo_telefono = :id) AS 'ocupado'" + 
            "FROM tipos_telefonos tt WHERE tt.id_tipo_telefono = :id", 
            nativeQuery = true)
    Optional<TiposTelefonos> findById(int id);

    List<TiposTelefonos> findByNombreTipoContaining(String name);

    boolean existsByNombreTipo(String nombre);

    @Query(value = "SELECT * FROM tipos_telefonos TB LEFT JOIN telefonos TA ON TB.id_tipo_telefono = TA.id_tipo_telefono WHERE TA.id_tipo_telefono = :idTipo", nativeQuery = true)
    List<Object[]> isUsed(@Param("idTipo") int idTipo);
}
