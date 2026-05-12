package com.ec25745.digitalid.model;

public class DigitalId {

    private String id;
    private String fullName;
    private IdentityStatus status;
    private boolean drivingRestricted;

    public DigitalId(String id, String fullName) {
        this.id = id;
        this.fullName = fullName;
        this.status = IdentityStatus.ACTIVE;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public IdentityStatus getStatus() {
        return status;
    }

    public void setStatus(IdentityStatus status) {
        this.status = status;
    }
    public boolean isDrivingRestricted() {
        return drivingRestricted;
    }
    
    public void setDrivingRestricted(boolean drivingRestricted) {
        this.drivingRestricted = drivingRestricted;
    }
}