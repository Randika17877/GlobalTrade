package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class WeatherDisruptionException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String location;

    public WeatherDisruptionException(String location, String message) {
        super(message);
        this.location = location;
    }

    public String getLocation() {
        return location;
    }
}
