package com.example.sempati.handler;

import lombok.Data;

@Data
public class ApiError<T> {

    private Exception<T> exception;

    private Integer code;

}
