package com.ec25745.digitalid.service;

import com.ec25745.digitalid.model.DigitalId;
import com.ec25745.digitalid.model.IdentityStatus;
import com.ec25745.digitalid.repository.DigitalIdRepository;

public class IdentityManagementService {

    private final DigitalIdRepository repository;

    public IdentityManagementService(DigitalIdRepository repository) {
        this.repository = repository;
    }

    public DigitalId createDigitalId(String id, String fullName) {
        if (repository.existsById(id)) {
            throw new IllegalArgumentException("Digital ID already exists");
        }

        DigitalId digitalId = new DigitalId(id, fullName);
        repository.save(digitalId);
        return digitalId;
    }

    public void updateStatus(String id, IdentityStatus newStatus) {
        DigitalId digitalId = repository.findById(id);

        if (digitalId == null) {
            throw new IllegalArgumentException("Digital ID not found");
        }

        digitalId.setStatus(newStatus);
    }
}