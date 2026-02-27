package mx.com.ficachi.fch_luca_back.commons.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.Collections;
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
}
