package com.sistema.notas.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class DefaultSort {

    public static final Sort CREATION_ASC = Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"));

    private DefaultSort() {
    }

    public static Pageable page(int page, int size) {
        return PageRequest.of(page, size, CREATION_ASC);
    }
}
