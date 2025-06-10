package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import jakarta.persistence.TemporalType;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.ModificacionesBD;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Temporal;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Repository
public interface ModificacionesBDRepository extends JpaRepository<ModificacionesBD, Long > {

    /**
     * Comprueba el número de modificaciones que se le han hecho al archivo .sql para generar empresas.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) FROM fch_luca_general.modificaciones_bd
            """,nativeQuery = true )
    int cantidadDeModificacinoesTotales();

    /**
     * Obtenemos la fecha de la ultima modificación registrada y lo convertimos a String.
     * @param zonaHoraria Zona Horaria para darle formato a las fechas extraidas.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT CONCAT('Actualizacion_', DATE_FORMAT(CONVERT_TZ(fecha_modificacion, 'UTC', :zonaHoraria), '%d%m%Y'))
                AS fecha_formateada
            FROM fch_luca_general.modificaciones_bd
            ORDER BY id_modificacion_bd DESC
            LIMIT 1
            """,nativeQuery = true )
    String nombreDelArchivoSQLActual(@Param("zonaHoraria") String zonaHoraria);

    /**
     * Retorna la lista de registros de modificaciones del archivo SQL.
     * @param filtroInicio Fecha de inicio seleccionada en el filtro.
     * @param filtroFinal Fecha final seleccionada en el filtro.
     * @param zonaHoraria Zona horaria a aplicar en los resultados.
     */
    @Transactional(readOnly = true)
    @Query(value = """
           SELECT CONCAT_WS(' ', us.nombre, us.nombres, us.primer_apellido, us.segundo_apellido) AS nombre,
                  DATE_FORMAT(CONVERT_TZ(reg.fecha_modificacion, 'UTC', :zonaHoraria), '%Y-%m-%d %T') AS fecha,
                  reg.direccion_ip
           FROM fch_luca_general.modificaciones_bd reg
           LEFT JOIN fch_luca_general.usuario_general us
               ON reg.id_usuario_general = us.id_usuario_general
           WHERE CONVERT_TZ(reg.fecha_modificacion, 'UTC', :zonaHoraria)
                 BETWEEN DATE(:filtroInicio) AND DATE(:filtroFinal);
        """, nativeQuery = true)
    Page<Map<String, Object>> obtenerRegistros(@Param("filtroInicio") @Temporal(TemporalType.TIMESTAMP) Date filtroInicio,
                                               @Param("filtroFinal") @Temporal(TemporalType.TIMESTAMP) Date filtroFinal,
                                               @Param("zonaHoraria") String zonaHoraria, Pageable pageable);


    @Transactional(readOnly = true)
    @Query(value = """
           SELECT CONCAT_WS(' ', us.nombre, us.nombres, us.primer_apellido, us.segundo_apellido) AS nombre,
           reg.fecha_modificacion as fecha,
           reg.direccion_ip
           FROM fch_luca_general.modificaciones_bd reg
           LEFT JOIN fch_luca_general.usuario_general us
               ON reg.id_usuario_general = us.id_usuario_general
           WHERE reg.fecha_modificacion BETWEEN :filtroInicio AND :filtroFinal
        """, nativeQuery = true)
    List<Map<String, Object>> obtenerRegistrosSinFormato(@Param("filtroInicio") @Temporal(TemporalType.TIMESTAMP) Date filtroInicio,
                                                         @Param("filtroFinal") @Temporal(TemporalType.TIMESTAMP) Date filtroFinal,Pageable pageable);
}