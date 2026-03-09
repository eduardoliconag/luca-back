package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import java.util.Set;

public class FormatosPermitidos {

    private FormatosPermitidos(){}

    public static final Set<String> formatosImagen = Set.of(".jpg", ".jpeg", ".png", ".webp", ".tif", ".tiff", ".pdf");
    public static final Set<String> formatosInformacionAdicional = Set.of(".pdf", ".xls", ".xlsx");

    // MIME reales permitidos (detectados por contenido, no por nombre)
    public static final Set<String> mimePermitidosEnReembolso = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/tiff",
            "application/pdf"
    );

    public static final Set<String> mimePermitidosEnInformacionAdicional = Set.of(
            "application/pdf",
            "application/vnd.ms-excel", // .xls
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", // .xlsx
            "application/x-tika-ooxml"
    );
}
