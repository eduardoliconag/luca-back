package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;


import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

public interface AbonosService {

    RespuestaAPI<Void> altaAbono(AltaAbonos nuevoAbono);
}
