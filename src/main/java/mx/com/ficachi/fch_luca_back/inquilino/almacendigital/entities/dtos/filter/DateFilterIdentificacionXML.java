package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter;


import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
public class DateFilterIdentificacionXML {

    LocalDateTime emisionInicio;
    LocalDateTime emisionFin;

    LocalDateTime timbradoInicio;
    LocalDateTime timbradoFin;
}
