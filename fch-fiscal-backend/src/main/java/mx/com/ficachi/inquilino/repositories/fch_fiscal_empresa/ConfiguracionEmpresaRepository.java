package mx.com.ficachi.inquilino.repositories.fch_fiscal_empresa;

import mx.com.ficachi.inquilino.models.fchfiscalempresa.ConfiguracionEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfiguracionEmpresaRepository extends JpaRepository<ConfiguracionEmpresa, Integer> {

}
