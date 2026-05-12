package mx.com.ficachi.fch_luca_back.commons.dto;

import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.IdentificacionXMLConsulta;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;


@Getter
@Setter
public class Paginacion<T> {

    private Integer page;
    private Integer pageSize;
    private Long totalItems;
    private Integer totalPages;
    private Boolean hasMore;
    private List<T> content;

    public static <T> Paginacion<T> paginacion(Page<T> pageResult) {
        Paginacion<T> p = new Paginacion<>();
        p.setPage(pageResult.getNumber());
        p.setPageSize(pageResult.getSize());
        p.setTotalItems(pageResult.getTotalElements());
        p.setTotalPages(pageResult.getTotalPages());
        p.setHasMore(pageResult.hasNext());
        p.setContent(pageResult.hasContent() ? pageResult.getContent() : Collections.emptyList());
        return p;
    }

    public static <T> Paginacion<T> paginacionPrevia(int pagina, int size, Long totalItems, int totalPages, boolean hasMore, List<T> content) {
        Paginacion<T> p = new Paginacion<>();
        p.setPage(pagina);
        p.setPageSize(size);
        p.setTotalItems(totalItems);
        p.setTotalPages(totalPages);
        p.setHasMore(hasMore);
        p.setContent(content != null ? content : Collections.emptyList());
        return p;
    }

    public static <T> Paginacion<T> paginacionVacia() {
        Paginacion<T> p = new Paginacion<>();
        p.setPage(0);
        p.setPageSize(0);
        p.setTotalItems(0L);
        p.setTotalPages(0);
        p.setHasMore(false);
        p.setContent(Collections.emptyList());
        return p;
    }


}
