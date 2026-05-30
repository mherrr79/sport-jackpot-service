package com.sporty.group.common.infra.rest;

import lombok.Data;

import java.util.Map;

@Data
public class Response<T> {

    private boolean successful = true;
    private Map<String, String> errors;
    private T payload;

    public Response() {
    }

    public Response(T payload) {
        this.payload = payload;
    }
}