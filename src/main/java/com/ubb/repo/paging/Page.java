package com.ubb.repo.paging;

import java.util.List;

public class Page<E> {
    private final List<E> elements;
    private final long totalCount;

    public Page(List<E> elements, long totalCount) {
        this.elements = elements;
        this.totalCount = totalCount;
    }

    public List<E> getElements() {
        return elements;
    }

    public long getTotalCount() {
        return totalCount;
    }
}
