package com.ec25745.digitalid.app;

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

        DigitalIdRepository repository =
                new DigitalIdRepository();

        IdentityManagementService identityService =
                new IdentityManagementService(repository);

        VerificationService verificationService =
                new VerificationService(repository);

        Organisation centralAuthority =
                new Organisation(
                        "Home Office",
                        OrganisationType.CENTRAL_AUTHORITY
                );

        boolean running = true;

        while (running) {

            System.out.println("\n=== Digital ID System ===");

            System.out.println("1. Create Digital ID");

            System.out.println("2. Update Digital ID Status");

            System.out.println("3. Bank Verification");

            System.out.println("4. Driving Licence Verification");

            System.out.println("5. Exit");

            System.out.print("Choose option: ");

            int choice = scanner.nextInt();

            scanner.nextLine();

            switch (choice) {

                case 1:

                    System.out.print("Enter ID: ");

                    String createId = scanner.nextLine();

                    System.out.print("Enter Full Name: ");

                    String fullName = scanner.nextLine();

                    identityService.createDigitalId(
                            centralAuthority,
                            createId,
                            fullName
                    );

                    System.out.println("Digital ID created.");

                    break;

                case 2:

                    System.out.print("Enter ID: ");

                    String updateId = scanner.nextLine();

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
                            centralAuthority,
                            updateId,
                            status
                    );

                    System.out.println("Status updated.");

                    break;

                case 3:

                    System.out.print("Enter ID: ");

                    String bankId = scanner.nextLine();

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

                    String drivingId = scanner.nextLine();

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

                    running = false;

                    System.out.println("System exited.");

                    break;

                default:

                    System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }
}