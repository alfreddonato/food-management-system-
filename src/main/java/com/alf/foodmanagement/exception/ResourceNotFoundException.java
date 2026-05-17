package com.alf.foodmanagement.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

	public ResourceNotFoundException() {
		super();
	}
    
}