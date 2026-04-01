package com.msccruises.host.app.acs.job.util;

import java.io.Serial;

public class MissingParameterException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -6501773789905421446L;

    public MissingParameterException(String parameterType, String parameterName) {
        super("This job requires a " + parameterType + " parameter called " + parameterName);
    }
}
