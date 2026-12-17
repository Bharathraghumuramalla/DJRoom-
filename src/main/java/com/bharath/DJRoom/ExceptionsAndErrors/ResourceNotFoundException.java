package com.bharath.DJRoom.ExceptionsAndErrors;

public class ResourceNotFoundException extends RuntimeException
{
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
