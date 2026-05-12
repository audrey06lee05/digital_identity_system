package com.ec25745.digitalid.strategy;

import com.ec25745.digitalid.model.DigitalId;

public interface VerificationStrategy {

    boolean verify(DigitalId digitalId);
}