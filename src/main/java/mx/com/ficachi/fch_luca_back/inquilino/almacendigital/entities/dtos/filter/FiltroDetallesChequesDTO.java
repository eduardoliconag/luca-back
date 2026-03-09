package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FiltroDetallesChequesDTO {

    private String emisor;
    private String uso;
    private String tipo;
    private String metodo;
    private String formaPago;
    private Long idCheque;
    private Integer page;
    private boolean esAbono = false;



}
