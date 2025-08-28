package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.FisicaRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class FisicaServiceImpl implements FisicaService {
    private final FisicaRepository fisicaRepository;
    Logger logger = Logger.getLogger(FisicaServiceImpl.class.getName());

    public FisicaServiceImpl(FisicaRepository fisicaRepository) {
        this.fisicaRepository = fisicaRepository;
    }

    /**
     * Metodo que comprueba los datos de la persona fisica.
     * @param fisica el objeto de la persona fisica que se desea validar
     * @return un mapa con los resultados de la validacion
     */
    @Override
    public Object comprobarFisica(Fisica fisica) {
        Map<String, Object> body = new HashMap<>();

        try{
            body.put(CADENA_NOMBRE, comprobarNombre(fisica.getNombre()));
            if(fisica.getNombres() != null && fisica.getNombres().trim().isEmpty()){
                fisica.setNombres(null);
            }
            body.put(CADENA_NOMBRES, comprobarCadenaNoRequerida(fisica.getNombres(), false));
            body.put(CADENA_PRIMERAPELLIDO, comprobarCadenaNoRequerida(fisica.getPrimerApellido(), true));
            if(fisica.getSegundoApellido() != null && fisica.getSegundoApellido().trim().isEmpty()){
                fisica.setSegundoApellido(null);
            }
            body.put(CADENA_SEGUNDOAPELLIDO, comprobarCadenaNoRequerida(fisica.getSegundoApellido(), false));
            return body; //Se guardo exitosamente

        }catch ( Exception e ){
            body.put(CADENA_NOMBRE,  CODIGO_SNFORMATO);
            body.put(CADENA_NOMBRES,  CODIGO_SNFORMATO);
            body.put(CADENA_PRIMERAPELLIDO,  CODIGO_SNFORMATO);
            body.put(CADENA_SEGUNDOAPELLIDO,  CODIGO_SNFORMATO);
            logger.log(Level.SEVERE, e.getMessage(), e);
            return body;
        }
    }

    /**
     * Al no ser requeridas pueden ser null y en caso de no serlo tendrán que ser validaddas.
     * @param cadena Cadena a validar.
     */
    private int comprobarCadenaNoRequerida(String cadena, boolean isRequerida) {
        if(cadena == null){
            return isRequerida ? CODIGO_VACIO : CODIGO_EXITO;
        }
        return ComDatosGen.comprobarCadenas(cadena);
    }

    /**
     * Metodo para guardar la persona física en la base de datos
     * @param fisica el objeto que contiene los datos de la persona fisica que se trata de guardar
     * @param persona el objeto que contiene los datos de la persona que se trata de guardar
     */
    @Override
    public void guardarFisica(Fisica fisica, Persona persona){
        fisica.setIdPersona(persona.getIdPersona());
        fisica.setNombre(ComDatosGen.capitalizeWords(fisica.getNombre()).trim());
        if(fisica.getNombres() != null && !fisica.getNombres().trim().isEmpty()) {
            fisica.setNombres(ComDatosGen.capitalizeWords(fisica.getNombres()));
        } else {
            fisica.setNombres(null);
        }
        fisica.setPrimerApellido(ComDatosGen.capitalizeWords(fisica.getPrimerApellido()).trim());
        if(fisica.getSegundoApellido() != null && !fisica.getSegundoApellido().trim().isEmpty()) {
            fisica.setSegundoApellido(ComDatosGen.capitalizeWords(fisica.getSegundoApellido()));
        } else {
            fisica.setSegundoApellido(null);
        }
        TenantContext.regresarAGeneral();
        fisicaRepository.save(fisica);
        TenantContext.regresarALastTenant();
    }

    /**
     * Metodo el cual es utilizado para actualizar los datos de una persona física
     * @param fisica el objeto que contiene los nuevos datos de la persona física
     */
    @Override
    public void actualizarFisica(Fisica fisica) {
        fisica.setNombre(ComDatosGen.capitalizeWords(fisica.getNombre()).trim());
        if(fisica.getNombres() != null && !fisica.getNombres().trim().isEmpty()) {
            fisica.setNombres(ComDatosGen.capitalizeWords(fisica.getNombres()));
        } else {
            fisica.setNombres(null);
        }
        fisica.setPrimerApellido(ComDatosGen.capitalizeWords(fisica.getPrimerApellido()).trim());
        if(fisica.getSegundoApellido() != null && !fisica.getSegundoApellido().trim().isEmpty()) {
            fisica.setSegundoApellido(ComDatosGen.capitalizeWords(fisica.getSegundoApellido()));
        } else {
            fisica.setSegundoApellido(null);
        }
        TenantContext.regresarAGeneral();
        fisicaRepository.save(fisica);
        TenantContext.regresarALastTenant();
    }

    /**
     *Permite comprobar un nombre de una persona
     * @param nombre recibe el nombre al comprobar
     * @return devuelve un 0 cuando el nombre cumple con el patron
     */
    @Override
    public Integer comprobarNombre ( String nombre ) {
        if(nombre != null && !nombre.isEmpty()) {
            if (ComDatosGen.comprobarCadenas(nombre) == 0) {
                return  CODIGO_EXITO;
            }return CODIGO_SNFORMATO;
        }return CODIGO_VACIO;
    }

    @Override
    public Optional<Fisica> buscarPorId(Long id) {
        return fisicaRepository.findPorIdFisica(id);
    }

}
