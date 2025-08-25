package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import org.apache.commons.io.FilenameUtils;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

public enum FilesPath {
    ABSOLUTE_PATH(File.separator.concat(CADENA_CARPETARAIZ).concat(File.separator.concat(CADENA_CARPETASISTEMA).concat(File.separator)));

    private String text;
    private static Logger logger = Logger.getLogger(FilesPath.class.getName());

    FilesPath(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        return text;
    }

    /**
     * Se encarga de darle formato a la cadena dada para que sea una ruta.
     * @param args Cadenas para hacer una ruta.
     */
    public static String pathGenerator(String... args) {
        StringBuilder generatedPath = new StringBuilder(CARACTER_VACIO);
        for (String s : args)
            if (generatedPath.toString().equals(CARACTER_VACIO)) {
                generatedPath.append(s);
            } else {
                generatedPath.append(File.separator + s);
            }
        return generatedPath.toString();
    }

    /**
     * Se encarga de subir a la BD y al servidor el archivo ingresado con la ruta dada.
     * @param file Archivo a subir.
     * @param ruta Ruta donde se va a almacenar el archivo.
     * @param conservarOriginal Indica si en caso de ya existir el archivo que se quiere subir debe conservar el nuevo
     *                          y el original o debe ser sobreescrito.
     * @throws IOException
     */
    public static JSONObject saveFile(InputStream file, String ruta, boolean conservarOriginal) throws IOException {
        JSONObject body = new JSONObject();

        try {
            // Construct the destination file path
            File destinationFile = new File(FilesPath.ABSOLUTE_PATH + ruta);
//            File destinationFile = new File(ruta);


            // Ensure parent directories exist
            if (!destinationFile.getParentFile().exists() && !destinationFile.getParentFile().mkdirs()) {
                body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
                body.put(KEY_MENSAJE, MENSAJE_ERROR_RUTACONTENEDOR);
                return body;
            }

            // Si se quiere conservar el original, evitar sobreescribir y generar un nombre único
            if (conservarOriginal) {
                destinationFile = handleFileConflict(destinationFile);
            }

            // Write the InputStream content to the file
            try (FileOutputStream outputStream = new FileOutputStream(destinationFile);
                 InputStream inStream = file) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }

            // Populate the response
            body.put(ARCHIVO_RUTA, destinationFile.getParent()  + File.separator);
            body.put(KEY_NOMBREARCHIVO, destinationFile.getName());
            body.put(KEY_ESTATUS, CODIGO_EXITO);

        } catch (IOException e) {
            e.printStackTrace();
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_SUBIDADEARCHIVO + e.getMessage());
        }
        return  body;
    }

    /**
     * En caso de ya existir el archivo en el servidor, entonces modifica el nombre del mismo para que no haya
     *  duplicidad.
     */
    private static File handleFileConflict(File file) {
        int count = 0;
        String baseName = FilenameUtils.getBaseName(file.getPath());
        String extension = CARACTER_PUNTO + FilenameUtils.getExtension(file.getPath());
        File uniqueFile = file;

        while (uniqueFile.exists()) {
            count++;
            uniqueFile = new File(file.getParent(), baseName + CARACTER_GUIONBAJO + count + extension);
        }

        return uniqueFile;
    }

    /**
     * Revisamos el tipo de contenido de un archivo por medio de su nombre.
     * @param fileName Nombre del archivo.
     * @return Tipo de contenido.
     */
    public static String determineContentType(String fileName) {
        if (fileName.endsWith(EXTENSION_PDF)) return TIPODECONTENIDO_PDF;
        if (fileName.endsWith(EXTENSION_JPG) || fileName.endsWith(EXTENSION_JPEG)) return TIPODECONTENIDO_JPG;
        if (fileName.endsWith(EXTENSION_PNG)) return TIPODECONTENIDO_PNG;
        if (fileName.endsWith(EXTENSION_TXT)) return TIPODECONTENIDO_TXT;
        return TIPODECONTENIDO_BINARIO; // Default binary type
    }

    /**
     * Se encarga de generar una ruta para la carpeta que almacenará los CFDIs descargados y en caso de que ya exista
     *  la elimina.
     * @param rfc RFC de la empresa que va a crear una carpeta.
     * @param conservar Indica si debe conservarse la carpeta en caso de que exista o debe eliminarse para reemplazarla.
     */
    public static String controlDeCarpetaDescargaMasiva(String rfc, boolean conservar) {
        String rutaCom = FilesPath.pathGenerator(
                String.valueOf(FilesPath.ABSOLUTE_PATH), rfc, CADENA_NOMBRE_CARPETACFDI);
        File carpeta = new File(rutaCom);

        if (!conservar && carpeta.exists() && carpeta.isDirectory()){
            FilesPath.eliminarCarpetaConContenido(carpeta);
        }
        return rutaCom;
    }

    /**
     * Elimina de manera recursiva todos los archivos y subdirectorios dentro de una carpeta,
     * y luego elimina la carpeta misma.
     *
     * Este método realiza lo siguiente:
     * 1. Verifica si el archivo proporcionado es un directorio.
     * 2. Si es un directorio, lista su contenido (archivos y subdirectorios).
     * 3. Recursivamente elimina cada archivo y subdirectorio dentro del directorio utilizando el mismo método.
     * 4. Una vez que todos los archivos y subdirectorios han sido eliminados, elimina la carpeta.
     *
     * El proceso se realiza de forma recursiva para asegurar que no se intente eliminar una carpeta
     * que aún contiene archivos o subdirectorios.
     *
     * @param carpeta La carpeta que se desea eliminar, incluyendo su contenido.
     */
    public static void eliminarCarpetaConContenido(File carpeta) {
        if (carpeta.isDirectory()) {
            // Listar todos los archivos y subdirectorios dentro de la carpeta
            String[] contenido = carpeta.list();
            if (contenido != null) {
                for (String archivo : contenido) {
                    File archivoTemp = new File(carpeta, archivo);
                    eliminarCarpetaConContenido(archivoTemp); // Eliminar recursivamente
                }
            }
        }
        boolean deleted = carpeta.delete();
        if (!deleted) {
            logger.log(Level.WARNING, "Error al eliminar la carpeta {}", carpeta.getName());
        }
    }

}