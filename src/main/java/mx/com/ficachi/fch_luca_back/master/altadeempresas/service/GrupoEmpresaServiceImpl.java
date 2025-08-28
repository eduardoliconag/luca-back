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

    /**
     * Metodo para guardar los datos de la relación entre un grupo y una empresa
     * @param grupoEmpresa el objeto que contiene los datos de la relación
     */
    @Override
    public void guardarGrupoEmpresa(GrupoEmpresa grupoEmpresa) {
        TenantContext.regresarAGeneral();
        grupoEmpresaRepository.save(grupoEmpresa);
        TenantContext.regresarALastTenant();
    }

    /**
     * Metodo para obtener el ID del GrupoEmpresa
     * @param idGrupoEmpresa el id con el cual se va a buscar el GrupoEmpresa
     * @return retorna el objeto con los datos del GrupoEmpresa si es que se encuentra
     */
    @Override
    public Optional<GrupoEmpresa> buscarPorIdGrupoEmpresa(Long idGrupoEmpresa) {
        return grupoEmpresaRepository.findById(idGrupoEmpresa);
    }

    /**
     * Obtener el GrupoEmpresa basándose en el ID de la empresa
     * @param idEmpresa el ID de la empresa con el cual se obtendrá el GrupoEmpresa
     * @return retorna el objeto con los datos del GrupoEmpresa
     */
    @Override
    public GrupoEmpresa buscarPorIdEmpresa(Long idEmpresa) {
        return grupoEmpresaRepository.findPorIdEmpresa(idEmpresa);
    }

    /**
     * Elimina la relación entre grupos y empresas con base al ID de la empresa
     * @param idEmpresa el ID de la empresa de la cual se eliminará la relación
     */
    @Override
    public void eliminarRelacion(Long idEmpresa) {
        grupoEmpresaRepository.deleteRelacion(idEmpresa);
    }

}