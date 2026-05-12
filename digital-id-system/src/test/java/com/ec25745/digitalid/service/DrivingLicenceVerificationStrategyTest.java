package com.ec25745.digitalid.strategy;

import com.ec25745.digitalid.model.DigitalId;
import com.ec25745.digitalid.model.IdentityStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class DrivingLicenceVerificationStrategyTest {

    @Test
    void restrictedDriverShouldFailVerification() {

        DigitalId digitalId =
                new DigitalId("ID100", "John Smith");

        digitalId.setStatus(IdentityStatus.ACTIVE);

        digitalId.setDrivingRestricted(true);

        DrivingLicenceVerificationStrategy strategy =
                new DrivingLicenceVerificationStrategy();

        boolean result = strategy.verify(digitalId);

        assertFalse(result);
    }
}