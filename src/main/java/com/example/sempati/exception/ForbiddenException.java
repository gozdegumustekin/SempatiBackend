package com.example.sempati.exception;

import com.example.sempati.enums.StatusCodeEnum;

public class ForbiddenException extends BaseException {
    public ForbiddenException(String message) {
        super(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR, message));
    }
}
