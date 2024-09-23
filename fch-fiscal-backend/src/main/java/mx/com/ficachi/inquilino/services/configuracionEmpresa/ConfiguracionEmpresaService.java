package mx.com.ficachi.inquilino.services.configuracionEmpresa;

import mx.com.ficachi.inquilino.models.fchfiscalempresa.ConfiguracionEmpresa;
import mx.com.ficachi.inquilino.repositories.fch_fiscal_empresa.ConfiguracionEmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConfiguracionEmpresaService{

    @Autowired(required=true)
    private ConfiguracionEmpresaRepository configuracionEmpresaRepository;

    public List<ConfiguracionEmpresa> obtenerConfiguracionesEmpresa() {
        return configuracionEmpresaRepository.findAll();
    }
}
