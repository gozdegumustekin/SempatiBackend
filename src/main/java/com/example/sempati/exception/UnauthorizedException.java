package com.example.sempati.exception;

import com.example.sempati.enums.StatusCodeEnum;

public class UnauthorizedException extends BaseException {
    public UnauthorizedException(String message) {
        super(new ErrorMessage(StatusCodeEnum.UNAUTHORIZED_ERROR, message));
    }
}
