package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.GrupoEmpresa;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.GrupoEmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GrupoEmpresaServiceImpl implements GrupoEmpresaService{
    @Autowired
    GrupoEmpresaRepository grupoEmpresaRepository;

    @Override
    public void guardarGrupoEmpresa(GrupoEmpresa grupoEmpresa) {
        grupoEmpresaRepository.save(grupoEmpresa);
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
