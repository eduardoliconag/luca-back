package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "anexos_generales")
public class AnexosGenerales {

    @Id
    @Column(name = "id_anexo_general")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_anexo_general;

    @Column(name = "nombre")
    private  String nombre;

    @Column(name = "ruta")
    private String ruta;
}
