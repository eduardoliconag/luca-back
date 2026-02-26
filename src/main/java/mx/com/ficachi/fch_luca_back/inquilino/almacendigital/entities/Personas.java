package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "personas")
public class Personas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "tipo", nullable = false)
    private String tipo;

    @Column(name = "nombre", length = 70)
    private String nombre;

    @Column(name = "nombres", length = 150)
    private String nombres;

    @Column(name = "primer_apellido", length = 70)
    private String primerApellido;

    @Column(name = "segundo_apellido", length = 70)
    private String segundoApellido;

    @Column(name = "razon_social", length = 100)
    private String razonSocial;

    @Column(name = "nombre_comercial", length = 100)
    private String nombreComercial;

    @Column(name = "rfc", nullable = false, length = 100)
    private String rfc;
}
