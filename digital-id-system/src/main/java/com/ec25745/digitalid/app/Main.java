package com.ec25745.digitalid.app;

import com.ec25745.digitalid.exception.UnauthorisedActionException;
import com.ec25745.digitalid.model.IdentityStatus;
import com.ec25745.digitalid.model.Organisation;
import com.ec25745.digitalid.model.OrganisationType;
import com.ec25745.digitalid.repository.DigitalIdRepository;
import com.ec25745.digitalid.service.IdentityManagementService;
import com.ec25745.digitalid.service.VerificationService;
import com.ec25745.digitalid.strategy.BankVerificationStrategy;
import com.ec25745.digitalid.strategy.DrivingLicenceVerificationStrategy;
import com.ec25745.digitalid.strategy.EmployerVerificationStrategy;
import com.ec25745.digitalid.strategy.ImmigrationVerificationStrategy;
import com.ec25745.digitalid.strategy.TaxVerificationStrategy;

import java.util.Collection;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        DigitalIdRepository repository = new DigitalIdRepository();

        IdentityManagementService identityService =
                new IdentityManagementService(repository);

        VerificationService verificationService =
                new VerificationService(repository);

        Organisation currentOrganisation = login(scanner);

        while (true) {

            System.out.println("\n=== Digital ID System ===");
            System.out.println(
                    "Logged in as: "
                            + currentOrganisation.getOrganisationName()
            );

            boolean isCentralAuthority =
                    currentOrganisation.getOrganisationType()
                            == OrganisationType.CENTRAL_AUTHORITY;

            if (isCentralAuthority) {
                printCentralAuthorityMenu();
            } else {
                printOrganisationMenu();
            }

            System.out.print("Choose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            try {

                if (isCentralAuthority) {
                    currentOrganisation = handleCentralAuthorityChoice(
                            choice,
                            scanner,
                            repository,
                            identityService,
                            verificationService,
                            currentOrganisation
                    );
                } else {
                    currentOrganisation = handleOrganisationChoice(
                            choice,
                            scanner,
                            repository,
                            verificationService,
                            currentOrganisation
                    );
                }

            } catch (UnauthorisedActionException exception) {

                System.out.println(
                        "Action rejected: "
                                + exception.getMessage()
                );

            } catch (IllegalArgumentException exception) {

                System.out.println(
                        "Request failed: "
                                + exception.getMessage()
                );
            }
        }
    }

    private static void printCentralAuthorityMenu() {
        System.out.println("1. Create Digital ID");
        System.out.println("2. Update Digital ID Status");
        System.out.println("3. Bank Verification");
        System.out.println("4. Driving Licence Verification");
        System.out.println("5. Tax Verification");
        System.out.println("6. Immigration Verification");
        System.out.println("7. Employer Verification");
        System.out.println("8. View All Digital IDs");
        System.out.println("9. Logout");
    }

    private static void printOrganisationMenu() {
        System.out.println("1. Bank Verification");
        System.out.println("2. Driving Licence Verification");
        System.out.println("3. Tax Verification");
        System.out.println("4. Immigration Verification");
        System.out.println("5. Employer Verification");
        System.out.println("6. Logout");
    }

    private static Organisation handleCentralAuthorityChoice(
            int choice,
            Scanner scanner,
            DigitalIdRepository repository,
            IdentityManagementService identityService,
            VerificationService verificationService,
            Organisation currentOrganisation
    ) {

        switch (choice) {

            case 1:
                createDigitalId(scanner, identityService, currentOrganisation);
                return currentOrganisation;

            case 2:
                updateDigitalIdStatus(scanner, repository, identityService, currentOrganisation);
                return currentOrganisation;

            case 3:
                verifyForBank(scanner, repository, verificationService);
                return currentOrganisation;

            case 4:
                handleDrivingLicenceMenu(scanner, repository, identityService, verificationService, currentOrganisation);
                return currentOrganisation;

            case 5:
                verifyForTax(scanner, repository, verificationService);
                return currentOrganisation;

            case 6:
                handleImmigrationMenu(scanner, repository, identityService, verificationService, currentOrganisation);
                return currentOrganisation;

            case 7:
                verifyForEmployer(scanner, repository, verificationService);
                return currentOrganisation;

            case 8:
                listAllDigitalIds(repository, verificationService);
                return currentOrganisation;

            case 9:
                System.out.println("Logging out...\n");
                return login(scanner);

            default:
                System.out.println("Invalid option.");
                return currentOrganisation;
        }
    }

    private static Organisation handleOrganisationChoice(
            int choice,
            Scanner scanner,
            DigitalIdRepository repository,
            VerificationService verificationService,
            Organisation currentOrganisation
    ) {

        switch (choice) {

            case 1:
                verifyForBank(scanner, repository, verificationService);
                return currentOrganisation;

            case 2:
                verifyForDrivingLicence(scanner, repository, verificationService);
                return currentOrganisation;

            case 3:
                verifyForTax(scanner, repository, verificationService);
                return currentOrganisation;

            case 4:
                verifyForImmigration(scanner, repository, verificationService);
                return currentOrganisation;

            case 5:
                verifyForEmployer(scanner, repository, verificationService);
                return currentOrganisation;

            case 6:
                System.out.println("Logging out...\n");
                return login(scanner);

            default:
                System.out.println("Invalid option.");
                return currentOrganisation;
        }
    }

    private static void createDigitalId(
            Scanner scanner,
            IdentityManagementService identityService,
            Organisation currentOrganisation
    ) {

        System.out.print("Enter ID: ");
        String createId = scanner.nextLine().toUpperCase();

        System.out.print("Enter Full Name: ");
        String fullName = scanner.nextLine();

        identityService.createDigitalId(
                currentOrganisation,
                createId,
                fullName
        );

        System.out.println("Digital ID created.");
    }

    private static void updateDigitalIdStatus(
            Scanner scanner,
            DigitalIdRepository repository,
            IdentityManagementService identityService,
            Organisation currentOrganisation
    ) {

        System.out.print("Enter ID: ");
        String updateId = scanner.nextLine().toUpperCase();

        if (!repository.existsById(updateId)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        System.out.println("1. ACTIVE");
        System.out.println("2. SUSPENDED");
        System.out.println("3. REVOKED");
        System.out.print("Choose status: ");

        int statusChoice = scanner.nextInt();
        scanner.nextLine();

        IdentityStatus status;

        switch (statusChoice) {

            case 1:
                status = IdentityStatus.ACTIVE;
                break;

            case 2:
                status = IdentityStatus.SUSPENDED;
                break;

            case 3:
                status = IdentityStatus.REVOKED;
                break;

            default:
                System.out.println("Invalid status.");
                return;
        }

        identityService.updateStatus(
                currentOrganisation,
                updateId,
                status
        );

        System.out.println("Status updated.");
    }

    private static void verifyForBank(
            Scanner scanner,
            DigitalIdRepository repository,
            VerificationService verificationService
    ) {

        System.out.print("Enter ID: ");
        String id = scanner.nextLine().toUpperCase();

        if (!repository.existsById(id)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        boolean result =
                verificationService.verify(
                        id,
                        new BankVerificationStrategy()
                );

        System.out.println("Bank verification result: " + result);
    }

    private static void verifyForDrivingLicence(
            Scanner scanner,
            DigitalIdRepository repository,
            VerificationService verificationService
    ) {

        System.out.print("Enter ID: ");
        String id = scanner.nextLine().toUpperCase();

        if (!repository.existsById(id)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        boolean result =
                verificationService.verify(
                        id,
                        new DrivingLicenceVerificationStrategy()
                );

        System.out.println("Driving licence verification result: " + result);
    }

    private static void verifyForTax(
            Scanner scanner,
            DigitalIdRepository repository,
            VerificationService verificationService
    ) {

        System.out.print("Enter ID: ");
        String id = scanner.nextLine().toUpperCase();

        if (!repository.existsById(id)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        boolean result =
                verificationService.verify(
                        id,
                        new TaxVerificationStrategy()
                );

        System.out.println("Tax verification result: " + result);
    }

    private static void verifyForImmigration(
            Scanner scanner,
            DigitalIdRepository repository,
            VerificationService verificationService
    ) {

        System.out.print("Enter ID: ");
        String id = scanner.nextLine().toUpperCase();

        if (!repository.existsById(id)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        boolean result =
                verificationService.verify(
                        id,
                        new ImmigrationVerificationStrategy()
                );

        System.out.println("Immigration verification result: " + result);
    }

    private static void verifyForEmployer(
            Scanner scanner,
            DigitalIdRepository repository,
            VerificationService verificationService
    ) {

        System.out.print("Enter ID: ");
        String id = scanner.nextLine().toUpperCase();

        if (!repository.existsById(id)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        boolean result =
                verificationService.verify(
                        id,
                        new EmployerVerificationStrategy()
                );

        System.out.println("Employer verification result: " + result);
    }

    private static void handleDrivingLicenceMenu(
            Scanner scanner,
            DigitalIdRepository repository,
            IdentityManagementService identityService,
            VerificationService verificationService,
            Organisation currentOrganisation
    ) {
        System.out.println("\n--- Driving Licence Options ---");
        System.out.println("1. Verify ID");
        System.out.println("2. Set driving restriction");
        System.out.println("3. Remove driving restriction");
        System.out.print("Choose option: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                verifyForDrivingLicence(scanner, repository, verificationService);
                break;
            case 2:
                setDrivingRestriction(scanner, repository, identityService, currentOrganisation, true);
                break;
            case 3:
                setDrivingRestriction(scanner, repository, identityService, currentOrganisation, false);
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void handleImmigrationMenu(
            Scanner scanner,
            DigitalIdRepository repository,
            IdentityManagementService identityService,
            VerificationService verificationService,
            Organisation currentOrganisation
    ) {
        System.out.println("\n--- Immigration Options ---");
        System.out.println("1. Verify ID");
        System.out.println("2. Set immigration restriction");
        System.out.println("3. Remove immigration restriction");
        System.out.print("Choose option: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                verifyForImmigration(scanner, repository, verificationService);
                break;
            case 2:
                setImmigrationRestriction(scanner, repository, identityService, currentOrganisation, true);
                break;
            case 3:
                setImmigrationRestriction(scanner, repository, identityService, currentOrganisation, false);
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void setDrivingRestriction(
            Scanner scanner,
            DigitalIdRepository repository,
            IdentityManagementService identityService,
            Organisation currentOrganisation,
            boolean restricted
    ) {
        System.out.print("Enter ID: ");
        String id = scanner.nextLine().toUpperCase();

        if (!repository.existsById(id)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        identityService.setDrivingRestriction(currentOrganisation, id, restricted);
        System.out.println("Driving restriction " + (restricted ? "set" : "removed") + ".");
    }

    private static void setImmigrationRestriction(
            Scanner scanner,
            DigitalIdRepository repository,
            IdentityManagementService identityService,
            Organisation currentOrganisation,
            boolean restricted
    ) {
        System.out.print("Enter ID: ");
        String id = scanner.nextLine().toUpperCase();

        if (!repository.existsById(id)) {
            System.out.println("Request failed: Digital ID not found");
            return;
        }

        identityService.setImmigrationRestriction(currentOrganisation, id, restricted);
        System.out.println("Immigration restriction " + (restricted ? "set" : "removed") + ".");
    }

    private static void listAllDigitalIds(DigitalIdRepository repository, VerificationService verificationService) {
        Collection<com.ec25745.digitalid.model.DigitalId> all = repository.findAll();

        if (all.isEmpty()) {
            System.out.println("No Digital IDs registered.");
            return;
        }

        BankVerificationStrategy bank = new BankVerificationStrategy();
        EmployerVerificationStrategy employer = new EmployerVerificationStrategy();
        DrivingLicenceVerificationStrategy driving = new DrivingLicenceVerificationStrategy();
        TaxVerificationStrategy tax = new TaxVerificationStrategy();
        ImmigrationVerificationStrategy immigration = new ImmigrationVerificationStrategy();

        System.out.println("\n" + "-".repeat(113));
        System.out.printf("%-10s %-20s %-12s %-14s %-6s %-10s %-9s %-6s %-12s%n",
                "ID", "Full Name", "Status", "Susp. History", "Bank", "Employer", "Driving", "Tax", "Immigration");
        System.out.println("-".repeat(113));

        for (com.ec25745.digitalid.model.DigitalId d : all) {
            System.out.printf("%-10s %-20s %-12s %-14s %-6s %-10s %-9s %-6s %-12s%n",
                    d.getId(),
                    d.getFullName(),
                    d.getStatus(),
                    d.hasSuspensionHistory() ? "YES" : "NO",
                    bank.verify(d)        ? "PASS" : "FAIL",
                    employer.verify(d)    ? "PASS" : "FAIL",
                    driving.verify(d)     ? "PASS" : "FAIL",
                    tax.verify(d)         ? "PASS" : "FAIL",
                    immigration.verify(d) ? "PASS" : "FAIL");
        }

        System.out.println("-".repeat(113));
    }

    private static Organisation login(Scanner scanner) {

        while (true) {

            System.out.println("=== Login ===");
            System.out.println("1. Central Authority");
            System.out.println("2. Bank");
            System.out.println("3. Driving Licence Authority");
            System.out.println("4. Tax Authority");
            System.out.println("5. Immigration Authority");
            System.out.println("6. Employer");
            System.out.println("7. Exit System");

            System.out.print("Choose organisation: ");

            int loginChoice = scanner.nextInt();
            scanner.nextLine();

            switch (loginChoice) {

                case 1:

                    System.out.print("Enter Central Authority PIN: ");
                    String pin = scanner.nextLine();

                    if (!pin.equals("1234")) {

                        System.out.println(
                                "Incorrect PIN. Please try again.\n"
                        );

                        break;
                    }

                    return new Organisation(
                            "Home Office",
                            OrganisationType.CENTRAL_AUTHORITY
                    );

                case 2:

                    return new Organisation(
                            "Bank Portal",
                            OrganisationType.BANK
                    );

                case 3:

                    return new Organisation(
                            "Driving Licence Authority",
                            OrganisationType.DRIVING_AUTHORITY
                    );

                case 4:

                    return new Organisation(
                            "Tax Authority",
                            OrganisationType.TAX_AUTHORITY
                    );

                case 5:

                    return new Organisation(
                            "Immigration Authority",
                            OrganisationType.IMMIGRATION_AUTHORITY
                    );

                case 6:

                    return new Organisation(
                            "Employer Portal",
                            OrganisationType.EMPLOYER
                    );

                case 7:

                    System.out.println("System exited.");
                    System.exit(0);
                    break;

                default:

                    System.out.println(
                            "Invalid choice. Please try again.\n"
                    );
            }
        }
    }
}