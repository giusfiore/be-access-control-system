package com.msccruises.host.app.acs.job.util;

import java.io.Serial;

public class InvalidParameterException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -1902852000492662830L;

    public InvalidParameterException(String parameterType, String actualValue) {
        super("This job requires a " + parameterType + " parameter but the value is: " + actualValue);
    }
}
