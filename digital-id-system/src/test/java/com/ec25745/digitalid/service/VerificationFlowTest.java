package com.ec25745.digitalid.service;

import com.ec25745.digitalid.model.IdentityStatus;
import com.ec25745.digitalid.model.Organisation;
import com.ec25745.digitalid.model.OrganisationType;
import com.ec25745.digitalid.repository.DigitalIdRepository;
import com.ec25745.digitalid.strategy.BankVerificationStrategy;
import com.ec25745.digitalid.strategy.DrivingLicenceVerificationStrategy;
import com.ec25745.digitalid.strategy.EmployerVerificationStrategy;
import com.ec25745.digitalid.strategy.ImmigrationVerificationStrategy;
import com.ec25745.digitalid.strategy.TaxVerificationStrategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VerificationFlowTest {

    private DigitalIdRepository repository;
    private IdentityManagementService identityService;
    private VerificationService verificationService;
    private Organisation centralAuthority;

    @BeforeEach
    void setup() {
        repository = new DigitalIdRepository();
        identityService = new IdentityManagementService(repository);
        verificationService = new VerificationService(repository);
        centralAuthority = new Organisation("Home Office", OrganisationType.CENTRAL_AUTHORITY);
    }

    @Test
    void bankReturnsTrueForActiveId() {
        identityService.createDigitalId(centralAuthority, "ID001", "Alice");
        assertTrue(verificationService.verify("ID001", new BankVerificationStrategy()));
    }

    @Test
    void bankReturnsFalseForSuspendedId() {
        identityService.createDigitalId(centralAuthority, "ID002", "Bob");
        identityService.updateStatus(centralAuthority, "ID002", IdentityStatus.SUSPENDED);
        assertFalse(verificationService.verify("ID002", new BankVerificationStrategy()));
    }

    @Test
    void drivingReturnsTrueWhenActiveAndNotRestricted() {
        identityService.createDigitalId(centralAuthority, "ID003", "Carol");
        assertTrue(verificationService.verify("ID003", new DrivingLicenceVerificationStrategy()));
    }

    @Test
    void drivingReturnsFalseWhenRestricted() {
        identityService.createDigitalId(centralAuthority, "ID004", "Dave");
        identityService.setDrivingRestriction(centralAuthority, "ID004", true);
        assertFalse(verificationService.verify("ID004", new DrivingLicenceVerificationStrategy()));
    }

    @Test
    void drivingReturnsTrueAfterRestrictionRemoved() {
        identityService.createDigitalId(centralAuthority, "ID005", "Eve");
        identityService.setDrivingRestriction(centralAuthority, "ID005", true);
        identityService.setDrivingRestriction(centralAuthority, "ID005", false);
        assertTrue(verificationService.verify("ID005", new DrivingLicenceVerificationStrategy()));
    }

    @Test
    void taxReturnsTrueForActiveIdNeverSuspended() {
        identityService.createDigitalId(centralAuthority, "ID006", "Frank");
        assertTrue(verificationService.verify("ID006", new TaxVerificationStrategy()));
    }

    @Test
    void taxReturnsFalseIfIdWasPreviouslySuspended() {
        identityService.createDigitalId(centralAuthority, "ID007", "Grace");
        identityService.updateStatus(centralAuthority, "ID007", IdentityStatus.SUSPENDED);
        identityService.updateStatus(centralAuthority, "ID007", IdentityStatus.ACTIVE);
        assertFalse(verificationService.verify("ID007", new TaxVerificationStrategy()));
    }

    @Test
    void immigrationReturnsTrueWhenNotRestricted() {
        identityService.createDigitalId(centralAuthority, "ID008", "Hana");
        assertTrue(verificationService.verify("ID008", new ImmigrationVerificationStrategy()));
    }

    @Test
    void immigrationReturnsFalseWhenRestricted() {
        identityService.createDigitalId(centralAuthority, "ID009", "Ivan");
        identityService.setImmigrationRestriction(centralAuthority, "ID009", true);
        assertFalse(verificationService.verify("ID009", new ImmigrationVerificationStrategy()));
    }

    @Test
    void immigrationReturnsTrueAfterRestrictionRemoved() {
        identityService.createDigitalId(centralAuthority, "ID010", "Julia");
        identityService.setImmigrationRestriction(centralAuthority, "ID010", true);
        identityService.setImmigrationRestriction(centralAuthority, "ID010", false);
        assertTrue(verificationService.verify("ID010", new ImmigrationVerificationStrategy()));
    }

    @Test
    void employerReturnsTrueForActiveId() {
        identityService.createDigitalId(centralAuthority, "ID011", "Karl");
        assertTrue(verificationService.verify("ID011", new EmployerVerificationStrategy()));
    }

    @Test
    void employerReturnsFalseForSuspendedId() {
        identityService.createDigitalId(centralAuthority, "ID012", "Lena");
        identityService.updateStatus(centralAuthority, "ID012", IdentityStatus.SUSPENDED);
        assertFalse(verificationService.verify("ID012", new EmployerVerificationStrategy()));
    }
}
