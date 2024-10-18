package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenFiscalRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RegimenFiscalServiceImpl implements RegimenFiscalService {

    @Autowired
    RegimenFiscalRepository regimenFiscalRepository;
    @Autowired
    TipoRegimenRepository tipoRegimenRepository;

    @Override
    public void guardarRegimenFiscal(RegimenFiscal regimenFiscal, Persona persona) {
        regimenFiscal.setIdPersona(persona.getIdPersona());
        regimenFiscalRepository.save(regimenFiscal);
    }

}
