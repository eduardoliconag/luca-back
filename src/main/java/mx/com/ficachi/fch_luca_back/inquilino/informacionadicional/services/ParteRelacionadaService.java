package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface ParteRelacionadaService {

    Map<String, Object> darDeAltaParteRelacionadaFisica(String nombre, String nombres, String primerA, String segundoA, String rfc);

    Map<String, Object> darDeAltaParteRelacionadaMoral(Long idRS, String razonS, String rfc);

}