package com.example.sempati.exception;

import com.example.sempati.enums.StatusCodeEnum;

public class PetNotFoundException extends BaseException {
    public PetNotFoundException(String message) {
        super(new ErrorMessage(StatusCodeEnum.NOT_FOUND, message));
    }
}
