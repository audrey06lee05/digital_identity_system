# Digital Identity Management System

## Overview

This project is a Java-based Digital Identity Management System developed using Maven.

The system allows authorised organisations to:
- create digital identities
- manage identity status
- verify identities using different verification strategies

---

## Features

- Digital ID creation
- Identity status management
- Verification strategies for:
  - Banks
  - Employers
  - Driving Licence Authorities
- Driving restriction verification
- Exception handling for unauthorised actions
- Automated CI pipeline

---

## Running the Project

Compile the project:

```bash
mvn compile
```

Run the application:

```bash
mvn exec:java -Dexec.mainClass="com.ec25745.digitalid.app.Main"
```

Run tests:

```bash
mvn test
```

---

## CI Pipeline

GitHub Actions automatically:
- builds the project
- runs all unit tests
- validates the Maven build

on every push to the main branch.

---

## Project Structure

```text
IOT452U_ec25745_individual_coursework
├── .github
│   └── workflows
│       └── ci.yml
└── digital-id-system
    ├── src
    │   ├── main/java/com/ec25745/digitalid
    │   │   ├── app
    │   │   ├── exception
    │   │   ├── model
    │   │   ├── repository
    │   │   ├── service
    │   │   └── strategy
    │   └── test/java/com/ec25745/digitalid
    ├── pom.xml
    └── .gitignore
```
