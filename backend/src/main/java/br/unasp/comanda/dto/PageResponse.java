package br.unasp.comanda.dto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Formato padrão das listagens paginadas (RNF08). */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    /**
     * RNF08 para listas calculadas em memória (ranking, comparativo de preços, séries de gráfico):
     * recorta a página pedida mantendo a ordem já definida pelo Service.
     */
    public static <T> PageResponse<T> of(List<T> lista, Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return new PageResponse<>(lista, 0, lista.size(), lista.size(), lista.isEmpty() ? 0 : 1);
        }
        int inicio = (int) Math.min(pageable.getOffset(), lista.size());
        int fim = Math.min(inicio + pageable.getPageSize(), lista.size());
        return of(new PageImpl<>(lista.subList(inicio, fim), pageable, lista.size()));
    }
}
