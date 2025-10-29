package com.example.sempati.enums;

import lombok.Getter;

@Getter
public enum StatusCodeEnum {

    SUCCESS(200, null),
    UNAUTHORIZED_ERROR(401, "Authorization Error"),
    BAD_REQUEST(400, "Bad Request"),
    FORBIDDEN_ERROR(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    INTERNAL_SERVER(500, "Internal Server"),
    BAD_GATEWAY(502, "Bad Gateway"),
    SERVICE_UNAVAILABLE(503, "Service Unavailable"),
    GATEWAY_TIME_OUT(504, "Gateway Time Out");


    private final Integer code;
    private final String errorMessage;


    StatusCodeEnum(Integer code, String errorMessage) {
        this.code = code;
        this.errorMessage = errorMessage;
    }


}
