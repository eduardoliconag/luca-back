package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.GrupoEmpresa;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface GrupoEmpresaService {
    void guardarGrupoEmpresa(GrupoEmpresa grupoEmpresa);
    Optional<GrupoEmpresa> buscarPorIdGrupoEmpresa (Long idGrupoEmpresa);

    GrupoEmpresa buscarPorIdEmpresa (Long idEmpresa);

    void eliminarRelacion(Long idEmpresa);
}
