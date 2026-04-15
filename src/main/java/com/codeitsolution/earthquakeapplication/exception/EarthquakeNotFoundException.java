package com.codeitsolution.earthquakeapplication.exception;
public class EarthquakeNotFoundException extends RuntimeException {

    public EarthquakeNotFoundException(String message)
    {
        super(message);
    }
}