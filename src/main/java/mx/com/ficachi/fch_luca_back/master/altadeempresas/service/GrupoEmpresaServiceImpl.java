package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.GrupoEmpresa;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.GrupoEmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GrupoEmpresaServiceImpl implements GrupoEmpresaService{
    private final GrupoEmpresaRepository grupoEmpresaRepository;

    public GrupoEmpresaServiceImpl(GrupoEmpresaRepository grupoEmpresaRepository) {
        this.grupoEmpresaRepository = grupoEmpresaRepository;
    }
    @Override
    public void guardarGrupoEmpresa(GrupoEmpresa grupoEmpresa) {
        TenantContext.regresarAGeneral();
        grupoEmpresaRepository.save(grupoEmpresa);
        TenantContext.regresarALastTenant();
    }

    @Override
    public Optional<GrupoEmpresa> buscarPorIdGrupoEmpresa(Long idGrupoEmpresa) {
        return grupoEmpresaRepository.findById(idGrupoEmpresa);
    }

    @Override
    public GrupoEmpresa buscarPorIdEmpresa(Long idEmpresa) {
        return grupoEmpresaRepository.findPorIdEmpresa(idEmpresa);
    }

    @Override
    public void eliminarRelacion(Long idEmpresa) {
        grupoEmpresaRepository.deleteRelacion(idEmpresa);
    }

}
