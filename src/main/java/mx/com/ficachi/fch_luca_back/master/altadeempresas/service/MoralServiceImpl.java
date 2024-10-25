package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.MoralRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenSocietarioRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MoralServiceImpl implements MoralService {

    @Autowired
    MoralRepository moralRepository;
    @Autowired
    RegimenSocietarioService regimenSocietarioService;

    @Override
    public int comprobarMoral(Moral moral) {
        if (moral.getRazonSocial()!=null && !moral.getRazonSocial().isEmpty()) {
            if (ComDatosGen.comprobarRazonSocial(moral.getRazonSocial()) == 0) {
                if (regimenSocietarioService.existeRegimenSocietario(moral.getIdRegimenSocietario())) {
                    if (moralRepository.existeRazonSocial(moral.getRazonSocial()) < 1) {
                        return 0; //Se guardo exitosament
                    }return 4; //La razón social ya existe
                }return 3; // el regimen no existe
            }return 2; //La razon Social no cumple con el patron
        }return 1; // La razón social se encuentra vacia o es nula
    }
    @Override
    public void guardarMoral(Moral moral, Persona persona){
        moral.setIdPersona(persona.getIdPersona());
        moral.setRazonSocial(ComDatosGen.capitalizeWords(moral.getRazonSocial()));
        moralRepository.save(moral);

    }
    @Override
    public int comprobarRazonSocial (String razonSocial){
        return ComDatosGen.comprobarRazonSocial(razonSocial);
    }
}
