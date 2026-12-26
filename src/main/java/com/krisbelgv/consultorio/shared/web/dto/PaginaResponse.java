package com.krisbelgv.consultorio.shared.web.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PaginaResponse<T>(
        List<T> contenido,
        int pagina,
        int tamanio,
        long totalElementos,
        int totalPaginas,
        boolean primera,
        boolean ultima
) {
    public static <E, T> PaginaResponse<T> fromPage(Page<E> page, Function<E, T> convertir){
        return new PaginaResponse<>(
                page.getContent().stream()
                        .map(convertir)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
