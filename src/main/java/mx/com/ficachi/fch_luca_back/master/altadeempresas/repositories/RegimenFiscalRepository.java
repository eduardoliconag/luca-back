package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegimenFiscalRepository extends JpaRepository<RegimenFiscal, Long> {
    public RegimenFiscal findByIdRegimenFiscal(Long id);
}
