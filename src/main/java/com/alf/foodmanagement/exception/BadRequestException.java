package com.alf.foodmanagement.exception;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

	public BadRequestException() {
		super();
	}
    
}