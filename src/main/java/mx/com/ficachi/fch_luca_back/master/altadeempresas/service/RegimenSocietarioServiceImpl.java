package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenSocietarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RegimenSocietarioServiceImpl implements RegimenSocietarioService{

    @Autowired
    RegimenSocietarioRepository regimenSocietarioRepository;

    @Override
    public boolean existeRegimenSocietario(Long idRegimenSocietario) {
        return regimenSocietarioRepository.existsByIdRegimenSocietario(idRegimenSocietario);
    }
}
