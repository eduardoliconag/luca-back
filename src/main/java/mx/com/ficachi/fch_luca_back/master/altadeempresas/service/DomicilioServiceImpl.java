package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Domicilio;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.DomicilioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PaisRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class DomicilioServiceImpl implements DomicilioService{
    private final DomicilioRepository domicilioRepo;
    private final PaisRepository paisRepo;

    public DomicilioServiceImpl(DomicilioRepository domicilioRepo, PaisRepository paisRepo) {
        this.domicilioRepo = domicilioRepo;
        this.paisRepo = paisRepo;
    }

    /**
     * Validamos que la cadena cumpla con la longitud adecuada.
     * @param value Cadena a revisar.
     * @param maxLength Limite de longitud que puede tener.
     */
    private int validateMaxLength(String value, int maxLength) {
        return value != null && value.length() > maxLength ? CODIGO_SNFORMATO : CODIGO_EXITO;
    }

    /**
     * Verificamos que todos los datos cumplan con su formato asignado.
     * @param domicilio Objeto con los datos.
     */
    @Override
    public Object comprobarDomicilio(Domicilio domicilio) {
        Map<String, Object> body = new HashMap<>();
        body.put(DOMICILIO_CALLE, comprobarCadena(domicilio.getCalle(), 3));
        body.put(DOMICILIO_NOINTERIOR, domicilio.getNoInterior() != null && !domicilio.getNoInterior().isEmpty() ?
                comprobarCadena(domicilio.getNoInterior(),2) : CODIGO_EXITO);
        body.put(DOMICILIO_NOEXTERIOR, comprobarCadena(domicilio.getNoExterior(), 2));
        body.put(DOMICILIO_ENTREENTRE, domicilio.getEntreEntre() != null && !domicilio.getEntreEntre().isEmpty() ?
                validateMaxLength(domicilio.getEntreEntre(),
                149) : CODIGO_EXITO);
        body.put(DOMICILIO_COLONIAFRACCIONAMIENTO, validateMaxLength(domicilio.getColoniaFraccionamiento(), 59));
        body.put(DOMICILIO_CP, comprobarCadena(domicilio.getCp(), 1));
        body.put(DOMICILIO_CIUDADPOBLACIONCOMUNIDAD, validateMaxLength(domicilio.getCiudadPoblacionComunidad(), 59));
        body.put(DOMICILIO_MUNICIPIODELEGACION, validateMaxLength(domicilio.getMunicipioDelegacion(), 59));
        body.put(DOMICILIO_ESTADO, validateMaxLength(domicilio.getEstado(), 59));
        body.put(DOMICILIO_PAIS, comprobarCadena(domicilio.getPais(), 4));
        body.put(DOMICILIO_REFERENCIA, validateMaxLength(domicilio.getReferencia(), 149));
        return body;
    }

    /**
     * Hacemos una ultima limpieza en los datos antes de subirlos a la BD.
     * @param domicilio Objeto que contiene los datos.
     */
    @Override
    public void guardarDomicilio(Domicilio domicilio) {
        domicilio.setCalle(corregirCadenas(domicilio.getCalle(), false));
        domicilio.setNoInterior(corregirCadenas(domicilio.getNoInterior(), true));
        domicilio.setNoExterior(corregirCadenas(domicilio.getNoExterior(), false));
        domicilio.setReferencia(corregirCadenas(domicilio.getReferencia(), true));
        domicilio.setEntreEntre(corregirCadenas(domicilio.getEntreEntre(), true));
        domicilio.setColoniaFraccionamiento(corregirCadenas(domicilio.getColoniaFraccionamiento(), false));
        domicilio.setCp(corregirCadenas(domicilio.getCp(), false));
        domicilio.setCiudadPoblacionComunidad(corregirCadenas(domicilio.getCiudadPoblacionComunidad(), false));
        domicilio.setMunicipioDelegacion(corregirCadenas(domicilio.getMunicipioDelegacion(), false));
        domicilio.setEstado(corregirCadenas(domicilio.getEstado(), false));
        domicilio.setPais(corregirCadenas(domicilio.getPais(), false));
        TenantContext.regresarAGeneral();
        domicilioRepo.save(domicilio);
        TenantContext.regresarALastTenant();
    }

    /**
     * Verificador de cadena el cual dependiendo de si la cadena puede o no ser null asignará un valor en caso de
     *  estar vació o ser nulo.
     * @param cadena Cadena a revisar.
     * @param canBNull Puede ser nulo?.
     */
    public String corregirCadenas(String cadena, boolean canBNull) {
        if (cadena == null) {
            return canBNull ? null : CARACTER_VACIO;
        }
        cadena = cadena.trim();
        return cadena.isEmpty() && canBNull ? null : cadena;
    }

    /**
     * Verificamos la cadena dependiendo del tipo que sea.
     * @param cadena Cadena a verificar.
     * @param type Tipo de formato a aplicar.
     */
    private Object comprobarCadena(String cadena, int type) {
        if (cadena == null || cadena.isEmpty()) {
            return CODIGO_VACIO;
        }
        return switch (type) {
            case 1 -> cadena.matches("^[0123456789]{0,10}$") ? CODIGO_EXITO : CODIGO_SNFORMATO;
            case 2 -> cadena.matches("^[a-zA-ZñáéíóúÑÁÉÍÓÚ1234567890/\\-]{1,45}$") ? CODIGO_EXITO : CODIGO_SNFORMATO;
            case 3 -> cadena.length() <= 254 ? CODIGO_EXITO : CODIGO_SNFORMATO;
            case 4 -> {

                int exists = paisRepo.existsNombrePais(cadena);
                yield exists > 0 ? CODIGO_EXITO : CODIGO_SNFORMATO;
            }
            default -> CODIGO_SNFORMATO;
        };
    }

}