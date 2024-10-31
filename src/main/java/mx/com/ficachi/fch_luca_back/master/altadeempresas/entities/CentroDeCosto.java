package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import jakarta.persistence.*;

@Entity
@Table (name ="centros_de_costos")
public class CentroDeCosto {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column (name = "id_centro_de_costo")
    private Long idCentroDeCosto;

    @Column (name = "nombre_centro_costo")
    private String nombreCentroDeCosto;

    public Long getIdCentroDeCosto() { return idCentroDeCosto; }

    public void setIdCentroDeCosto(Long idCentroDeCosto) {
        this.idCentroDeCosto = idCentroDeCosto;
    }

    public String getNombreCentroDeCosto() {
        return nombreCentroDeCosto;
    }

    public void setNombreCentroDeCosto(String nombreCentroDeCosto) {
        this.nombreCentroDeCosto = nombreCentroDeCosto;
    }
}
