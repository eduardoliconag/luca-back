package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name = "regimenes_societario")
public class RegimenSocietario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = REGIMENSOCIETARIO_ID)
    private Long idRegimenSocietario;

    @Column(name = REGIMENSOCIETARIO_TIPOREGIMEN_ID)
    private Long idTipoRegimenSocietario;

    @Column(name = REGIMENSOCIETARIO_NOMBRE)
    private String nombreRegimenSocietario;

    @Column(name = CADENA_CLAVE)
    private String clave;

}