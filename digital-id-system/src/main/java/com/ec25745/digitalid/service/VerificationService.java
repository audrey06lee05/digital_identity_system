package com.ec25745.digitalid.service;

import com.ec25745.digitalid.model.DigitalId;
import com.ec25745.digitalid.repository.DigitalIdRepository;
import com.ec25745.digitalid.strategy.VerificationStrategy;

public class VerificationService {

    private final DigitalIdRepository repository;

    public VerificationService(DigitalIdRepository repository) {
        this.repository = repository;
    }

    public boolean verify(String id, VerificationStrategy strategy) {
        DigitalId digitalId = repository.findById(id);

        if (digitalId == null) {
            return false;
        }

        return strategy.verify(digitalId);
    }
}