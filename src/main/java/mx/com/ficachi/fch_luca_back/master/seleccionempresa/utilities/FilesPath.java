package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.io.File;

public enum FilesPath {
    ABSOLUTE_PATH(File.separator.concat("srv").concat(File.separator.concat("luca_files").concat(File.separator))); // carpeta srv del usuario, cualquier SO, a partir de la raiz.

    private String text;

    FilesPath(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        return text;
    }
}
