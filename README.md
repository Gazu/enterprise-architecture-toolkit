# enterprise-java-toolkit

[![Java](https://img.shields.io/badge/Java-21-blue)](https://www.oracle.com/java/)
[![Gradle](https://img.shields.io/badge/Build-Gradle-02303A)](https://gradle.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Architecture](https://img.shields.io/badge/Style-Clean%20Architecture-black)](#)

Lightweight Java utilities for backend applications that need explicit validation, guarded mapping, and predictable result handling.

## Why this repository exists

This repository packages three reusable utilities I commonly apply in enterprise projects:

- **ValidationChain** for structural input validation at system boundaries.
- **ConditionalMapper** for guarded, null-safe mapping without nested `if` blocks.
- **OperationResult** for explicit success/failure modeling in application and integration flows.

The goal is not to create a framework. The goal is to provide a small, focused toolkit with practical value in real-world backend systems.

## Design principles

- Clear APIs over magic abstractions
- Explicit control flow over hidden exceptions
- Reusable utilities with low coupling
- Clean Architecture friendly boundaries
- Enterprise-oriented naming and documentation

## Modules

### ValidationChain
A fluent validator for request DTOs, messaging payloads, and adapter-layer contracts.

```java
ValidationChain.ofRequired(request)
    .within(CreateUserRequest::person, "person", person -> person
        .notBlank(Person::name, "name")
        .notBlank(Person::email, "email"))
    .withinEach(CreateUserRequest::contacts, "contacts", contact -> contact
        .notBlank(Contact::type, "type"))
    .validate();
```

### ConditionalMapper
A small utility to navigate nested structures and map only when the chain remains valid.

```java
List<String> itemCodes = ConditionalMapper.of(order)
    .notNull()
    .pathList(Order::items)
    .map(items -> items.stream().map(Item::code).toList())
    .orElse(List.of());
```

### OperationResult
A sealed result model to represent success and failure without relying on exceptions as flow control.

```java
OperationResult<Customer> result = customerGateway.findById(customerId);

String response = result.fold(
    failure -> "Customer not available",
    success -> success.value().name()
);
```

## Technology

- Java 21
- Gradle Kotlin DSL
- JUnit 5

## Project structure

```text
src/main/java/io/github/sergiomb/toolkit
├── mapping
├── result
└── validation
```

## Build

```bash
gradle clean test
```

> Note: this repository uses Gradle configuration, but the Gradle wrapper is not included in this package because the environment used to assemble the artifact does not provide Gradle to generate wrapper binaries.

## Documentation

- [README en español](README.es.md)
- [ValidationChain guide](docs/validation-chain.md)
- [ConditionalMapper guide](docs/conditional-mapper.md)
- [OperationResult guide](docs/operation-result.md)

## Positioning

This repository is intentionally written to reflect a backend engineering profile focused on:

- architecture discipline
- maintainable utility design
- enterprise Java practices
- modernization of critical systems

## Author

**Sergio Marín Boza**  
Senior Software Architect | Backend | Mission-Critical Systems
