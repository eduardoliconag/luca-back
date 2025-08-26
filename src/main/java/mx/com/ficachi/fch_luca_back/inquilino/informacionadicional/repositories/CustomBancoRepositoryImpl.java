package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Este repositorio es especial porque es diferente a lo habitual, esto se debe a que para la consulta se hace uso
 *  de 2 BD, la general que contiene la tabla 'bancos' y la BD actual que pertenece a la empresa previamente seleccionada
 *  en la cual se ubican la tabla 'bancos_empresa'.
 */
@Repository
public class CustomBancoRepositoryImpl implements CustomBancoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Permite extraer de manera dinamica el contenido de bancos y bancos_empresa, esto debido a que haciendo uso de
     *  diferentes herramientas podemos asignara dinamicamente la BD de donde se optienen los bancos_empresa.
     * @param bd Tenant de la emrpesa actual.
     * @param nombre Cadena que nos sirve para filtrar los resultados.
     * @param pageable Número de la pagina que se desea visualizar.
     * @return Lista de bancos que fusiona 2 tablas de diferentes BD.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<Map<String, Object>> obtenerBancosDinamico(String bd, String nombre, Pageable pageable) {
        // Query for paginated results
        String query = """
            WITH fabBan AS (
                SELECT id_banco AS id_real, nombre_banco AS nombre, false AS custom
                FROM fch_luca_general.bancos
                WHERE clave != 999 AND nombre_banco LIKE CONCAT('%%', :nombre, '%%')
                ORDER BY nombre_banco
            ),
            empBan AS (
                SELECT id_banco_empresa AS id_real, nombre AS nombre, true AS custom
                FROM %s.bancos_empresa
                WHERE nombre LIKE CONCAT('%%', :nombre, '%%')
                ORDER BY nombre
            ),
            title AS (
                SELECT -1 AS id_real, 'Fábrica' AS nombre, false AS custom
                FROM fabBan
                WHERE (SELECT COUNT(*) FROM fabBan) > 0
                UNION
                SELECT * FROM fabBan
                UNION
                SELECT -1 AS id_real, 'Empresa' AS nombre, true AS custom
                WHERE (SELECT COUNT(*) FROM empBan) > 0
                UNION
                SELECT * FROM empBan
            )
            SELECT JSON_OBJECT(
                'id',
                CASE WHEN id_real != -1 THEN ROW_NUMBER() OVER (ORDER BY custom, id_real) ELSE -1 END,
                'id_real',
                id_real,
                'firstRow',
                nombre,
                'custom',
                custom
            ) AS json_result
            FROM title
            LIMIT :limit OFFSET :offset
        """;

        // Asignamos la BD de la empresa en su ubicación correspondiente en el query.
        String formattedQuery = String.format(query, bd);

        // Terminamos de asignar los demás parametros al query.
        Query nativeQuery = entityManager.createNativeQuery(formattedQuery);
        nativeQuery.setParameter("nombre", nombre);
        nativeQuery.setParameter("limit", pageable.getPageSize());
        nativeQuery.setParameter("offset", pageable.getOffset());

        // Obtenemos los resultados despues de ser seccionados y filtrados con los anteriores parametros.
        @SuppressWarnings("unchecked")
        List<String> rawResults = nativeQuery.getResultList();

        // Creamos 2 objetos que nos permitiran asignarle a los resultados un formato uniforme para mapearlos con los
        //    datos requeridos.
        ObjectMapper objectMapper = new ObjectMapper();
        List<Map<String, Object>> resultList = new ArrayList<>();

        // Convertimos todos los resultados obtenidos a un formato mapeado.
        for (String rawResult : rawResults) {
            try {
                Map<String, Object> resultMap = objectMapper.readValue(rawResult, new TypeReference<Map<String, Object>>() {});
                resultList.add(resultMap);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Error parsing JSON result", e);
            }
        }

        // Hacemos una segunda consulta solo para obtener el número total de resultados.
        String countQuery = """
            WITH fabBan AS (
                SELECT id_banco AS id_real
                FROM fch_luca_general.bancos
                WHERE clave != 999 AND nombre_banco LIKE CONCAT('%%', :nombre, '%%')
            ),
            empBan AS (
                SELECT id_banco_empresa AS id_real
                FROM %s.bancos_empresa
                WHERE nombre LIKE CONCAT('%%', :nombre, '%%')
            ),
            title AS (
                SELECT id_real
                FROM fabBan
                UNION
                SELECT id_real
                FROM empBan
            )
            SELECT COUNT(*) FROM title
        """;

        // De la misma manera que hicimos al inicio vamos a asignar dinamicamente el tenant y parametros al query.
        String formattedCountQuery = String.format(countQuery, bd);
        Query countNativeQuery = entityManager.createNativeQuery(formattedCountQuery);
        countNativeQuery.setParameter("nombre", nombre);

        long total = ((Number) countNativeQuery.getSingleResult()).longValue();

        // Retornamos la lista principal de una manera paginada.
        return new PageImpl<>(resultList, pageable, total);
    }
}