package com.sporty.group.common.infra.rest;

import com.sporty.group.common.usecase.BeanAwareUseCasePublisher;

import java.util.List;


public class BaseController extends BeanAwareUseCasePublisher {

    public <T> Response<Page<T>> response(List<T> items, int page, int size, Long totalSize) {
        return new Response<>(new Page<>(items, page, size, totalSize));
    }

    protected <T> Response<T> response(T payload) {
        return new Response<>(payload);
    }

}