# enterprise-java-toolkit

[![Java](https://img.shields.io/badge/Java-21-blue)](https://www.oracle.com/java/)
[![Gradle](https://img.shields.io/badge/Build-Gradle-02303A)](https://gradle.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Architecture](https://img.shields.io/badge/Style-Clean%20Architecture-black)](#)

Utilidades Java livianas para aplicaciones backend que requieren validación explícita, mapeo seguro y manejo predecible de resultados.

## Propósito del repositorio

Este repositorio agrupa tres utilidades reutilizables que suelo aplicar en proyectos empresariales:

- **ValidationChain** para validación estructural en los límites del sistema.
- **ConditionalMapper** para mapeo null-safe sin `if` anidados.
- **OperationResult** para modelar éxito y falla de forma explícita en flujos de aplicación e integración.

No busca ser un framework. Busca ser un toolkit pequeño, claro y útil para escenarios backend reales.

## Principios de diseño

- APIs claras antes que abstracciones innecesarias
- Flujo explícito antes que excepciones ocultas
- Utilidades reutilizables y de bajo acoplamiento
- Compatibilidad con Clean Architecture
- Enfoque enterprise en nombres y documentación

## Componentes

### ValidationChain
Validador fluido para DTOs de entrada, payloads de mensajería y contratos de capa adaptadora.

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
Utilidad para navegar estructuras anidadas y mapear solo cuando la cadena sigue siendo válida.

```java
List<String> itemCodes = ConditionalMapper.of(order)
    .notNull()
    .pathList(Order::items)
    .map(items -> items.stream().map(Item::code).toList())
    .orElse(List.of());
```

### OperationResult
Modelo sellado para representar éxito o falla sin usar excepciones como flujo principal.

```java
OperationResult<Customer> result = customerGateway.findById(customerId);

String response = result.fold(
    failure -> "Cliente no disponible",
    success -> success.value().name()
);
```

## Tecnología

- Java 21
- Gradle Kotlin DSL
- JUnit 5

## Estructura del proyecto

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

> Nota: el repositorio quedó configurado con Gradle, pero el wrapper no fue incluido en este paquete porque el entorno usado para generar el artefacto no tenía Gradle instalado para crear los binarios del wrapper.

## Documentación

- [README in English](README.md)
- [Guía de ValidationChain](docs/validation-chain.md)
- [Guía de ConditionalMapper](docs/conditional-mapper.md)
- [Guía de OperationResult](docs/operation-result.md)

## Posicionamiento

Este repositorio está redactado para reflejar un perfil orientado a:

- arquitectura backend
- diseño mantenible de utilidades
- prácticas enterprise en Java
- modernización de sistemas críticos

## Autor

**Sergio Marín Boza**  
Arquitecto de Software Senior | Backend | Sistemas críticos
