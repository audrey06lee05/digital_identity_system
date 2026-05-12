package com.ec25745.digitalid.service;

import com.ec25745.digitalid.exception.UnauthorisedActionException;
import com.ec25745.digitalid.model.Organisation;
import com.ec25745.digitalid.model.OrganisationType;
import com.ec25745.digitalid.repository.DigitalIdRepository;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class IdentityManagementServiceTest {

    @Test
    public void bankCannotCreateDigitalId() {

        DigitalIdRepository repository = new DigitalIdRepository();

        IdentityManagementService service =
                new IdentityManagementService(repository);

        Organisation bank =
                new Organisation("Barclays", OrganisationType.BANK);

        assertThrows(
                UnauthorisedActionException.class,
                () -> service.createDigitalId(bank, "ID100", "Audrey Lee")
        );
    }

    @Test
        void centralAuthorityCanCreateDigitalId() {

        DigitalIdRepository repository = new DigitalIdRepository();

        IdentityManagementService service =
                new IdentityManagementService(repository);

        Organisation centralAuthority =
                new Organisation(
                        "Home Office",
                        OrganisationType.CENTRAL_AUTHORITY
                );

        service.createDigitalId(
                centralAuthority,
                "ID002",
                "Audrey Lee"
        );

        assertNotNull(repository.findById("ID002"));
        }
}