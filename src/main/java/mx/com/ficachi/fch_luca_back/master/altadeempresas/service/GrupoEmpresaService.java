package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface GrupoEmpresaService {
    public int darDeAltaGrupo( String nombre, int estatus );
    public void buscarGrupo( Long idEmpresa );
    public List<Map<String, Object>> obtenerUnGrupoDeUnaEmpresa(Long idCliente );
}
