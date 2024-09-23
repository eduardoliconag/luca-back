package mx.com.ficachi.inquilino.services.balanzaDeComprobacion;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.Balanza;
import mx.com.ficachi.inquilino.models.fchfiscalempresa.ConfiguracionEmpresa;
import mx.com.ficachi.inquilino.repositories.balanzaDeComprobacion.BalanzaRepository;
import mx.com.ficachi.inquilino.repositories.fch_fiscal_empresa.ConfiguracionEmpresaRepository;
import mx.com.ficachi.inquilino.utilities.UsuarioActual;
import mx.com.ficachi.master.login.models.entities.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class BalanzaService {

    @Autowired
    private BalanzaRepository balanzaRepository;
    @Autowired
    private UsuarioActual usuario;
    @Autowired
    private ConfiguracionEmpresaRepository configuracion;

    @Transactional
    public Balanza datosBalanza(Balanza balanza) {
        balanza.setIdConfiguracionEmpresa(configuracion.findById(1).orElseThrow().getIdConfiguracionEmpresa());
        balanza.setIdUsuario(usuario.getUsuario().getIdUsuario());
        balanza.setNombreBalanza(balanza.getNombreBalanza());
        balanza.setFecha(new Date());

        return balanzaRepository.save(balanza);

    }
}
