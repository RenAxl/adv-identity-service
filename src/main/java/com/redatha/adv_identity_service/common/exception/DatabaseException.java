package com.redatha.adv_identity_service.common.exception;

public class DatabaseException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    public DatabaseException (String msg) {
        super(msg);
    }
}
