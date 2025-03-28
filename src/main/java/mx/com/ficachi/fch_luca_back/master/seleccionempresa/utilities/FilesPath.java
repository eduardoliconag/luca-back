package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import javax.print.attribute.standard.Media;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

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

    /**
     * Se encarga de darle formato a la cadena dada para que sea una ruta.
     * @param args Cadenas para hacer una ruta.
     * @return
     */
    public static String pathGenerator(String... args) {
        StringBuilder generatedPath = new StringBuilder("");
        for (String s : args)
            if (generatedPath.toString().equals("")) {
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

            // Ensure parent directories exist
            if (!destinationFile.getParentFile().exists() && !destinationFile.getParentFile().mkdirs()) {
                body.put("Estado", "5");
                body.put("Mensaje", "Falló al crear la ruta contenedora.");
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
            body.put("Ruta", destinationFile.getParent()  + File.separator);
            body.put("FileName", destinationFile.getName());
            body.put("Estado", "0");

        } catch (IOException e) {
            e.printStackTrace();
            body.put("Estado", "5");
            body.put("Mensaje", "Falla en la subida del archivo: " + e.getMessage());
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
        String extension = "." + FilenameUtils.getExtension(file.getPath());
        File uniqueFile = file;

        while (uniqueFile.exists()) {
            count++;
            uniqueFile = new File(file.getParent(), baseName + "_" + count + extension);
        }

        return uniqueFile;
    }

    /**
     * Revisamos el tipo de contenido de un archivo por medio de su nombre.
     * @param fileName Nombre del archivo.
     * @return Tipo de contenido.
     */
    public static String determineContentType(String fileName) {
        if (fileName.endsWith(".pdf")) return "application/pdf";
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) return "image/jpeg";
        if (fileName.endsWith(".png")) return "image/png";
        if (fileName.endsWith(".txt")) return "text/plain";
        return "application/octet-stream"; // Default binary type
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
        carpeta.delete();
    }

}