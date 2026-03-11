package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonaDTO {

    private Boolean esFisica;
    private String nombre;
    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private String razonSocial;
    private String nombreComercial;
    private String rfc;

    private Boolean rfcGenerico;

    @Getter
    @Setter
    public static class PersonaReturn{
        private Long idPersona;
        private String emisor;
        private String rfc;
    }
}
