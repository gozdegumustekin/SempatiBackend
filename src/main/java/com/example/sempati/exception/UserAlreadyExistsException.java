package com.example.sempati.exception;

import com.example.sempati.enums.StatusCodeEnum;

public class UserAlreadyExistsException extends BaseException {
    public UserAlreadyExistsException(String message) {
        super(new ErrorMessage(StatusCodeEnum.BAD_REQUEST, message));
    }
}
