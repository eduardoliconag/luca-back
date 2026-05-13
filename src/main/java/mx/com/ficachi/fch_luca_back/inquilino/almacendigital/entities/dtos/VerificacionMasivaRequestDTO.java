package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Description;

import java.util.List;

@Setter
@Getter
public class VerificacionMasivaRequestDTO {

    @Schema(
            description = "Modo de verificación masiva, ALL (TODOS), SELECTED_IDS (SOLO SELECCIONADOS), INDETERMINATE (EXCLUIDOS) " ,
            example = "ALL"
    )
    private ModoVerificacionMasiva mode;

    @JsonProperty("ids")
    @JsonAlias("Ids")
    @Schema(description = "Lista de IDs (depende del modo)", example = "[1, 2, 3]")
    private List<Long> ids;

    @JsonProperty("ejercicio")
    @Schema(description = "Ejercicio fiscal", example = "2026")
    private Long ejercicio;

    @JsonProperty("periodo")
    @Schema(description = "Periodo", example = "1")
    private Long periodo;

    public enum ModoVerificacionMasiva {
        ALL,
        SELECTED_IDS,
        INDETERMINATE
    }

}
