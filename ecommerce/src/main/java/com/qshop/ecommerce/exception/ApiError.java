package com.qshop.ecommerce.exception;


import java.time.LocalDateTime;

//This serves as the structure for our error response

public record ApiError (
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path
){

}
