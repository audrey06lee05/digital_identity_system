# Digital Identity Management System

## Repository

https://github.com/audrey06lee05/IOT452U_ec25745_individual_coursework

---

## Overview

A console-based backend system for managing digital identities across a federated ecosystem of organisations. A central authority controls identity creation and management, while other organisations can verify identities according to their own domain-specific rules.

The system is built in Java using Maven and follows a layered architecture with the Strategy pattern applied for organisation-specific verification logic.

---

## How to Run

From the `digital-id-system` directory:

Compile:
```bash
mvn compile
```

Run:
```bash
mvn exec:java -Dexec.mainClass="com.ec25745.digitalid.app.Main"
```

Run tests:
```bash
mvn test
```

At the login screen, select an organisation. The Central Authority PIN is `1234`.

---

## System Structure

```text
digital-id-system/src/main/java/com/ec25745/digitalid/
├── app/
│   └── Main.java                          - entry point, console menus
├── model/
│   ├── DigitalId.java                     - core identity model
│   ├── IdentityStatus.java                - ACTIVE, SUSPENDED, REVOKED
│   ├── Organisation.java                  - represents a participating organisation
│   └── OrganisationType.java              - enum of organisation types
├── repository/
│   └── DigitalIdRepository.java           - in-memory identity store
├── service/
│   ├── IdentityManagementService.java     - create, update, restrictions
│   └── VerificationService.java           - runs verification strategies
├── strategy/
│   ├── VerificationStrategy.java          - interface
│   ├── BankVerificationStrategy.java      - checks active status
│   ├── EmployerVerificationStrategy.java  - checks active status
│   ├── DrivingLicenceVerificationStrategy.java - checks active + no driving restriction
│   ├── TaxVerificationStrategy.java       - checks active + no suspension history
│   └── ImmigrationVerificationStrategy.java   - checks active + no immigration restriction
└── exception/
    └── UnauthorisedActionException.java   - thrown when access is denied
```

---

## Main Components

**IdentityManagementService** handles all identity operations and is restricted to the Central Authority. It enforces business rules such as preventing updates to revoked IDs and permanently recording suspension history.

**VerificationService** delegates verification to a strategy based on the requesting organisation. Each strategy applies rules relevant to that organisation's domain.

**Strategy Pattern** — each organisation type has its own verification strategy, making it straightforward to add new organisation types without changing existing code.

**Layered Architecture** — the presentation layer (`Main.java`) calls the service layer, which calls the repository layer. Layers only interact with the layer directly below them.

**Audit Logging** — key actions (identity creation, status changes, restriction updates, verification requests) are printed to the console with an `[AUDIT]` prefix.

---

## Organisations

| Organisation | Can Create/Update IDs | Verification Logic |
|---|---|---|
| Central Authority | Yes (PIN protected) | All operations |
| Bank | No | Active status only |
| Employer | No | Active status only |
| Driving Licence Authority | No | Active + no driving restriction |
| Tax Authority | No | Active + no prior suspension |
| Immigration Authority | No | Active + no immigration restriction |

---

## CI Pipeline

GitHub Actions runs on every push to `main`. It builds the project and runs all 15 unit tests automatically.
