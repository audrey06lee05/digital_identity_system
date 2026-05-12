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

        boolean running = true;

        while (running) {

            System.out.println("\n=== Digital ID System ===");
            System.out.println(
                    "Logged in as: "
                            + currentOrganisation.getOrganisationName()
            );

            System.out.println("1. Create Digital ID");
            System.out.println("2. Update Digital ID Status");
            System.out.println("3. Bank Verification");
            System.out.println("4. Driving Licence Verification");
            System.out.println("5. Logout");

            System.out.print("Choose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            try {

                switch (choice) {

                    case 1:

                        if (currentOrganisation.getOrganisationType()
                                != OrganisationType.CENTRAL_AUTHORITY) {

                            System.out.println(
                                    "You do not have permission to create Digital IDs."
                            );

                            break;
                        }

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
                        break;

                    case 2:

                        if (currentOrganisation.getOrganisationType()
                                != OrganisationType.CENTRAL_AUTHORITY) {

                            System.out.println(
                                    "You do not have permission to update Digital IDs."
                            );

                            break;
                        }

                        System.out.print("Enter ID: ");
                        String updateId = scanner.nextLine().toUpperCase();

                        if (!repository.existsById(updateId)) {
                            System.out.println("Request failed: Digital ID not found");
                            break;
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
                                continue;
                        }

                        identityService.updateStatus(
                                currentOrganisation,
                                updateId,
                                status
                        );

                        System.out.println("Status updated.");
                        break;

                    case 3:

                        System.out.print("Enter ID: ");
                        String bankId = scanner.nextLine().toUpperCase();

                        if (!repository.existsById(bankId)) {
                            System.out.println("Request failed: Digital ID not found");
                            break;
                        }

                        boolean bankResult =
                                verificationService.verify(
                                        bankId,
                                        new BankVerificationStrategy()
                                );

                        System.out.println(
                                "Bank verification result: "
                                        + bankResult
                        );

                        break;

                    case 4:

                        System.out.print("Enter ID: ");
                        String drivingId = scanner.nextLine().toUpperCase();

                        if (!repository.existsById(drivingId)) {
                            System.out.println("Request failed: Digital ID not found");
                            break;
                        }

                        boolean drivingResult =
                                verificationService.verify(
                                        drivingId,
                                        new DrivingLicenceVerificationStrategy()
                                );

                        System.out.println(
                                "Driving licence verification result: "
                                        + drivingResult
                        );

                        break;

                    case 5:

                        System.out.println("Logging out...\n");
                        currentOrganisation = login(scanner);
                        break;

                    default:

                        System.out.println("Invalid option.");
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

        scanner.close();
    }

    private static Organisation login(Scanner scanner) {

        while (true) {

            System.out.println("=== Login ===");
            System.out.println("1. Central Authority");
            System.out.println("2. Bank");
            System.out.println("3. Driving Licence Authority");
            System.out.println("4. Exit System");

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