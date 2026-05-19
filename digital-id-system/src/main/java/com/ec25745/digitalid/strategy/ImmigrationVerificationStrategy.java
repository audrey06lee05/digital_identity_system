package com.ec25745.digitalid.strategy;

import com.ec25745.digitalid.model.DigitalId;
import com.ec25745.digitalid.model.IdentityStatus;

public class ImmigrationVerificationStrategy implements VerificationStrategy {

    @Override
    public boolean verify(DigitalId digitalId) {
        return digitalId.getStatus() == IdentityStatus.ACTIVE
                && !digitalId.isImmigrationRestricted();
    }
}