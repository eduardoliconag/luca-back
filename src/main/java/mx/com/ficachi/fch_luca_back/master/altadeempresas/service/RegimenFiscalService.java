package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import org.springframework.stereotype.Service;

@Service
public interface RegimenFiscalService {
    public void guardarRegimenFiscal(RegimenFiscal regimenFiscal, Persona persona);
}
