package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

public enum TipoPersona {
        Fisica,   // Persona física
        Moral;    // Persona moral

    // Método para convertir String a TipoPersona sin importar mayúsculas/minúsculas
    public static TipoPersona fromString(String tipo) {
        if (tipo != null) {
            for (TipoPersona t : TipoPersona.values()) {
                // Compara el nombre de la constante ignorando mayúsculas/minúsculas
                if (t.name().equalsIgnoreCase(tipo)) {
                    return t;
                }
            }
        }
        throw new IllegalArgumentException("No enum constant " + tipo);
    }
}


