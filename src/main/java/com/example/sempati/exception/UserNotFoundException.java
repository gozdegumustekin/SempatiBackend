package com.example.sempati.exception;

import com.example.sempati.enums.StatusCodeEnum;

public class UserNotFoundException extends BaseException {
    public UserNotFoundException(String message) {
        super(new ErrorMessage(StatusCodeEnum.NOT_FOUND, message));
    }
}
