package com.alf.foodmanagement.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.alf.foodmanagement.dto.ResponseStructure;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 🔴 Resource Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleNotFound(ResourceNotFoundException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.NOT_FOUND.value());
        response.setMessage("Resource Not Found");
        response.setData(ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    // 🔴 DB Constraint Error (Using Predefined Exception)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseStructure<String>> handleDBException(DataIntegrityViolationException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Database Constraint Violation");
        response.setData("Duplicate or invalid data entered");

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
 // 🔴 Bad Request
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseStructure<String>> handleBadRequest(BadRequestException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(400);
        response.setMessage("Bad Request");
        response.setData(ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // 🔴 Generic Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseStructure<String>> handleGeneral(Exception ex) {

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setMessage("Something went wrong");
        response.setData(ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}