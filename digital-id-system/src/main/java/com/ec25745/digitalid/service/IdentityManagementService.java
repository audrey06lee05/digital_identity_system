package com.ec25745.digitalid.service;

import com.ec25745.digitalid.exception.UnauthorisedActionException;
import com.ec25745.digitalid.model.DigitalId;
import com.ec25745.digitalid.model.IdentityStatus;
import com.ec25745.digitalid.model.Organisation;
import com.ec25745.digitalid.model.OrganisationType;
import com.ec25745.digitalid.repository.DigitalIdRepository;

public class IdentityManagementService {

    private final DigitalIdRepository repository;

    public IdentityManagementService(DigitalIdRepository repository) {
        this.repository = repository;
    }

    public DigitalId createDigitalId(Organisation organisation, String id, String fullName) {
        checkCentralAuthority(organisation);

        if (repository.existsById(id)) {
            throw new IllegalArgumentException("Digital ID already exists");
        }

        DigitalId digitalId = new DigitalId(id, fullName);
        repository.save(digitalId);
        return digitalId;
    }

    public void updateStatus(Organisation organisation, String id, IdentityStatus newStatus) {
        checkCentralAuthority(organisation);

        DigitalId digitalId = repository.findById(id);

        if (digitalId == null) {
            throw new IllegalArgumentException("Digital ID not found");
        }

        if (digitalId.getStatus() == IdentityStatus.REVOKED) {
            throw new IllegalArgumentException("Revoked Digital IDs cannot be updated");
        }

        digitalId.setStatus(newStatus);
    }

    private void checkCentralAuthority(Organisation organisation) {
        if (organisation.getOrganisationType() != OrganisationType.CENTRAL_AUTHORITY) {
            throw new UnauthorisedActionException("Only central authority can manage Digital IDs");
        }
    }
}