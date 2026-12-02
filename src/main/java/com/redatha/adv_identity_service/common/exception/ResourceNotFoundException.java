package com.redatha.adv_identity_service.common.exception;

public class ResourceNotFoundException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException (String msg) {
        super(msg);
    }

}
