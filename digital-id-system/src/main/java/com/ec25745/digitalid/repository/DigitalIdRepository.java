package com.ec25745.digitalid.repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.ec25745.digitalid.model.DigitalId;

public class DigitalIdRepository {

    private final Map<String, DigitalId> digitalIds = new HashMap<>();

    public void save(DigitalId digitalId) {
        digitalIds.put(digitalId.getId(), digitalId);
    }

    public DigitalId findById(String id) {
        return digitalIds.get(id);
    }

    public boolean existsById(String id) {
        return digitalIds.containsKey(id);
    }

    public Collection<DigitalId> findAll() {
        return digitalIds.values();
    }
}