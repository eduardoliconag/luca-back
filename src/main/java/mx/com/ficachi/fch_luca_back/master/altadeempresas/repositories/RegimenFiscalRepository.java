package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegimenFiscalRepository extends JpaRepository<RegimenFiscal, Long> {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.regimenes_fiscales WHERE id_regimen_fiscal = :id
            """,nativeQuery = true )
    public Optional<RegimenFiscal> findPorIdRegimenFiscal(Long id);

    @Transactional(readOnly = true)
    @Query( value = """
            SELECT * FROM fch_luca_general.regimenes_fiscales ue WHERE ue.id_regimen_fiscal IN :listaRegimenes;
            """, nativeQuery = true)
    List<RegimenFiscal> obtenerPorListaDeIds(@Param("listaRegimenes")List<Long> listaIdUsuario);

    @Transactional
    @Modifying
    @Query( value = """
            DELETE FROM fch_luca_general.regimenes_fiscales WHERE id_persona = :idPersona AND id_tipo_regimen IN 
            (:listaIdsTipoRegimen);
            """, nativeQuery = true)
    public void eliminarListaDeRegimenes(@Param("listaIdsTipoRegimen")List<Long> listaIdsTipoRegimen,
                               @Param("idPersona") Long idPersona);
}
