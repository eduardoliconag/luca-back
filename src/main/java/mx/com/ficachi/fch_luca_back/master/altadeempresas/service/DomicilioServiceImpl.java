package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Domicilio;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.DomicilioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PaisRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DomicilioServiceImpl implements DomicilioService{
    @Autowired
    DomicilioRepository domicilioRepo;
    @Autowired
    PaisRepository paisRepo;
    @Autowired
    private final TenantService tenantService;

    public DomicilioServiceImpl(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    /**
     * Validamos que la cadena cumpla con la longitud adecuada.
     * @param value Cadena a revisar.
     * @param maxLength Limite de longitud que puede tener.
     */
    private int validateMaxLength(String value, int maxLength) {
        return value != null && value.length() > maxLength ? 2 : 0;
    }

    /**
     * Verificamos que todos los datos cumplan con su formato asignado.
     * @param domicilio Objeto con los datos.
     */
    @Override
    public Object comprobarDomicilio(Domicilio domicilio) {
        Map<String, Object> body = new HashMap<>();
        body.put("calle", comprobarCadena(domicilio.getCalle(), 3));
        body.put("no_interior", domicilio.getNoInterior() != null && !domicilio.getNoInterior().isEmpty() ?
                comprobarCadena(domicilio.getNoInterior(),2) : 0);
        body.put("no_exterior", comprobarCadena(domicilio.getNoExterior(), 2));
        body.put("entre_entre", domicilio.getEntreEntre() != null && !domicilio.getEntreEntre().isEmpty() ?
                validateMaxLength(domicilio.getEntreEntre(),
                149) : 0);
        body.put("colonia_fraccionamiento", validateMaxLength(domicilio.getColoniaFraccionamiento(), 59));
        body.put("cp", comprobarCadena(domicilio.getCp(), 1));
        body.put("ciudad_poblacion_comunidad", validateMaxLength(domicilio.getCiudadPoblacionComunidad(), 59));
        body.put("municipio_delegacion", validateMaxLength(domicilio.getMunicipioDelegacion(), 59));
        body.put("estado", validateMaxLength(domicilio.getEstado(), 59));
        body.put("pais", comprobarCadena(domicilio.getPais(), 4));
        body.put("referencia", validateMaxLength(domicilio.getReferencia(), 149));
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
        domicilioRepo.save(domicilio);
    }

    /**
     * Verificador de cadena el cual dependiendo de si la cadena puede o no ser null asignará un valor en caso de
     *  estar vació o ser nulo.
     * @param cadena Cadena a revisar.
     * @param canBNull Puede ser nulo?.
     */
    public String corregirCadenas(String cadena, boolean canBNull) {
        if (cadena == null) {
            return canBNull ? null : "";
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
            return 1;
        }
        return switch (type) {
            case 1 -> cadena.matches("^[0123456789]{0,10}$") ? 0 : 2;
            case 2 -> cadena.matches("^[a-zA-ZñáéíóúÑÁÉÍÓÚ1234567890/\\-]{1,45}$") ? 0 : 2;
            case 3 -> cadena.length() <= 254 ? 0 : 2;
            case 4 -> {

                tenantService.changeTenant(TenantContext.BDRECURSOS);
                boolean exists = paisRepo.existsByNombre(cadena);
                tenantService.changeTenant(TenantContext.getLastTenantId());
                yield exists ? 0 : 2;
            }
            default -> 2;
        };
    }

}