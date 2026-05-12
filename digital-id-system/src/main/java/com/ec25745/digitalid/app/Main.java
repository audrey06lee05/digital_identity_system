package com.ec25745.digitalid.app;

import com.ec25745.digitalid.model.IdentityStatus;
import com.ec25745.digitalid.model.Organisation;
import com.ec25745.digitalid.model.OrganisationType;
import com.ec25745.digitalid.repository.DigitalIdRepository;
import com.ec25745.digitalid.service.IdentityManagementService;
import com.ec25745.digitalid.service.VerificationService;
import com.ec25745.digitalid.strategy.BankVerificationStrategy;

public class Main {

    public static void main(String[] args) {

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
                "ID001",
                "Audrey Lee"
        );

        service.updateStatus(
                centralAuthority,
                "ID001",
                IdentityStatus.SUSPENDED
        );

        System.out.println(
                repository.findById("ID001").getStatus()
        );

        VerificationService verificationService =
                new VerificationService(repository);

        boolean bankResult =
                verificationService.verify(
                        "ID001",
                        new BankVerificationStrategy()
                );

        System.out.println(
                "Bank verification result: " + bankResult
        );
    }
}