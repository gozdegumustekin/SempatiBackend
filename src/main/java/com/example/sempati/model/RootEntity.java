package com.example.sempati.model;

import com.example.sempati.handler.ApiError;
import lombok.Data;

@Data
public class RootEntity<T> {

    private Integer status;
    private T payload;
    private ApiError<T> error;

    public static <T> RootEntity<T> success(T data) {
        RootEntity<T> response = new RootEntity<T>();
        response.setError(null);
        response.setStatus(200);
        response.setPayload(data);
        return response;
    }

    public static <T> RootEntity<T> error(ApiError<T> error) {
        RootEntity<T> response = new RootEntity<T>();
        response.setPayload(null);
        response.setStatus(400);
        response.setError(error);
        return response;
    }
}
