package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegimenFiscalRepository extends JpaRepository<RegimenFiscal, Long> {
    public Optional<RegimenFiscal> findByIdRegimenFiscal(Long id);
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT * FROM regimenes_fiscales ue WHERE ue.id_usuario_empresa IN :listaRegimenes;
            """, nativeQuery = true)
    List<RegimenFiscal> obtenerPorListaDeIds(@Param("listaRegimenes")List<Long> listaIdUsuario);
}
