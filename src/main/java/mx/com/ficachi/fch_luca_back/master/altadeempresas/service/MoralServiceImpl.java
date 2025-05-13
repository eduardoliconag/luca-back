package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.MoralRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class MoralServiceImpl implements MoralService {

    private final MoralRepository moralRepository;

    public MoralServiceImpl(MoralRepository moralRepository) {
        this.moralRepository = moralRepository;
    }

    //Comprueba que la razon social no este vacia y que el nombre cumpla con el patron
    @Override
    public Object comprobarMoral(Moral moral) {
        Map<String, Object> body = new HashMap<>();

        body.put(MORAL_RAZONSOCIAL, CODIGO_SNFORMATO);

        if (moral.getRazonSocial() == null || moral.getRazonSocial().isEmpty()) {
            body.replace(MORAL_RAZONSOCIAL, CODIGO_VACIO);
            return body;
        }

        if (ComDatosGen.comprobarRazonSocial(moral.getRazonSocial()) != CODIGO_EXITO) {
            body.replace(MORAL_RAZONSOCIAL, CODIGO_SNFORMATO);
            return body;
        }

        if (moralRepository.existsByPropiedadIgnoreCaseAndAccent(moral.getRazonSocial()) == 1) {
            body.replace(MORAL_RAZONSOCIAL, CODIGO_EXISTENTE);
            return body;
        }
        body.replace(MORAL_RAZONSOCIAL, CODIGO_EXITO);
        return body;
    }

    /**
     * Guarda una persona moral
     * @param moral obtiene todas las propiedades del objeto de persona moral
     * @param persona de este objeto obtiene el id_persona para asignarla a la persona moral
     */
    @Override
    public void guardarMoral(Moral moral, Persona persona){
        moral.setIdPersona(persona.getIdPersona());
        String rS = ComDatosGen.capitalizeWords(moral.getRazonSocial().trim());
        moral.setRazonSocial(rS.isEmpty() ? null : rS);
        TenantContext.regresarAGeneral();
        moralRepository.save(moral);
        TenantContext.regresarALastTenant();

    }

    //Hace el guardado de una persona moral
    @Override
    public void guardarMoral(Moral moral) {
        String rS = ComDatosGen.capitalizeWords(moral.getRazonSocial().trim());
        moral.setRazonSocial(rS.isEmpty() ? null : rS);
        TenantContext.regresarAGeneral();
        moralRepository.save(moral);
        TenantContext.regresarALastTenant();
    }

    //Metodo independiente para comprobar que la razon social fue correctamente ingresada respecto al patron
    @Override
    public int comprobarRazonSocial (String razonSocial){
        return ComDatosGen.comprobarRazonSocial(razonSocial);
    }

    //Busca una persona moral por el id
    @Override
    public Optional<Moral> buscarPersonaMoral(Long idMoral) {
        return moralRepository.findPorIdMoral(idMoral);
    }
}