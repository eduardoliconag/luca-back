package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.BancoEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BancoEmpresaRepository extends JpaRepository<BancoEmpresa, Long> {

    /**
     * Consulta la BD general para comparar la cadena dada con el nombre de cada uno de los bancos existentes en la tabla
     *  bancos y buscar coincidencias.
     * @param nombre Cadena que se valida para encontrar coincidencias.
     */
    @Query( value = """
            SELECT COUNT(*) FROM fch_luca_general.bancos WHERE nombre_banco = :nombre
            """, nativeQuery = true)
    int existPorNombreBancoGeneral(@Param("nombre") String nombre );

    /**
     * Compara la cadena dada con el nombre de cada uno de los bancos empresa existentes en la tabla
     *  bancos_empresa y buscar coincidencias.
     * @param nombre Cadena que se valida para encontrar coincidencias.
     */
    @Query( value = """
            SELECT COUNT(*) FROM bancos_empresa WHERE nombre = :nombre
            """, nativeQuery = true)
    int existPorNombreBancoEmpresa(@Param("nombre") String nombre );

}