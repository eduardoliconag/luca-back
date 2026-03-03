package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CustomBancoRepositoryImpl;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BancoServiceImpl implements BancoService{

    private final CustomBancoRepositoryImpl bancoRepo;

    public BancoServiceImpl(CustomBancoRepositoryImpl bancoRepo) {
        this.bancoRepo = bancoRepo;
    }

    /**
     * Mezclamos los resultados de la tabla general.Bancos y empresaActual.Bancos_Empresa las cuales son afectadas por
     *  el filtro dado y devuelven una lista unica como resultado.
     * @param filtro Cadena que sirve de filtro.
     */
    @Override
    public List<Map<String, Object>> obtenerFusionDeBancos(String filtro, int pagina) {
        Pageable pageable = PageRequest.of(pagina, 10);
        return bancoRepo.obtenerBancosDinamico(TenantContext.getCurrentTenant(),filtro, pageable).getContent();
    }
}