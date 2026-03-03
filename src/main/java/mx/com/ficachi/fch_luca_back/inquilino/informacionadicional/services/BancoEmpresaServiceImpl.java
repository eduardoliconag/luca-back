package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.BancoEmpresa;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.BancoEmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_CAPITAL_NOMBRE;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_ESTADO;

@Service
public class BancoEmpresaServiceImpl implements BancoEmpresaService{

    private final BancoEmpresaRepository bancoEmpresaRepo;

    public BancoEmpresaServiceImpl(@Autowired BancoEmpresaRepository bancoEmpresaRepo) {
        this.bancoEmpresaRepo = bancoEmpresaRepo;
    }

    /**
     * Comprobamos que los datos recibidos sean consistentes con el formato de la BD y luego se suben a la misma.
     * @param nom Nombre del banco que se quiere crear.
     * @param rSocial Razón Social del banco que se quiere crear.
     */
    @Override
    public Map<String, Object> darDeAltaBancoEmpresa(String nom, String rSocial) {
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("Estado", 5);

        resultado.put(CADENA_CAPITAL_NOMBRE, ComDatosGen.comprobarCadenasAlfY20Simb(nom));
        int validacionRS = ComDatosGen.comprobarCadenasAlfY20Simb(rSocial);

        resultado.put("RazonSocial", validacionRS == 2 ? validacionRS : 0);
        if(resultado.get(CADENA_CAPITAL_NOMBRE).equals(0) &&
                (bancoEmpresaRepo.existPorNombreBancoGeneral(nom) > 0 ||
                    bancoEmpresaRepo.existPorNombreBancoEmpresa(nom) > 0)){
                resultado.put(CADENA_CAPITAL_NOMBRE, 3);
        }

        Long idExistente = bancoEmpresaRepo.getIdBancoEmpresa(nom, rSocial);
        resultado.put("idGenerado",  idExistente);


        
        if(resultado.get(CADENA_CAPITAL_NOMBRE).equals(0) && resultado.get("RazonSocial").equals(0)){
            BancoEmpresa nuevo = new BancoEmpresa();

            nuevo.setNombre(nom);
            nuevo.setRazonSocial(rSocial);
            BancoEmpresa bancoGuardado = bancoEmpresaRepo.save(nuevo);
            resultado.put(CADENA_ESTADO, 0);
            resultado.put("idGenerado", bancoGuardado.getIdBancoEmpresa());
            resultado.put(CADENA_CAPITAL_NOMBRE, bancoGuardado.getNombre());
            resultado.put("RazonSocial", bancoGuardado.getRazonSocial());
        }
        return resultado;
    }
}