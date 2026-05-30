package com.sporty.group.common.infra.rest;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import lombok.Data;

@Data
public class Page<T> {

    private List<T> items = new ArrayList<>();
    private Integer page;
    private Integer size;
    private Long totalSize;

    public Page() {
    }

    public Page(List<T> items) {
        this.items = items;
    }

    public Page(List<T> items, Integer page, Integer size, Long totalSize) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalSize = totalSize;
    }

    public Integer getSize() {
        return Objects.nonNull(size) ? size : items.size();
    }
}
