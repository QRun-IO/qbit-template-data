# QBit Template: Data

Template repository for creating QQQ Data QBits - reference data with table prefixing, sync processes, and Liquibase generation.

## What is a Data QBit?

Data QBits provide reusable reference data sets that applications consume. They support:
- **Table prefixing** for multi-instance deployment
- **Sync processes** with natural key upsert
- **Liquibase generation** for schema management
- **PossibleValueSources** for dropdown lookups

## Quick Start

This local candidate uses **Java 21**, Maven 3.9.11 and **QQQ 4.3.0-RC.1**. Install `qbit-build-parent` and its guardrails at `3.0.0-RC.1` and the matching QQQ artifacts locally first. Keep the example unpublished. Create your repository, rename its Maven coordinates and Java package/classes, then run `mvn clean verify`. See [Getting Started](docs/00-getting-started.md).

## Structure

```
src/main/java/com/kingsrook/qbits/example/
├── ExampleDataQBitConfig.java       # Configuration
├── ExampleDataQBitProducer.java     # QBit registration
├── model/
│   ├── ExampleEntity.java
│   └── ExampleChildEntity.java
├── sync/
│   ├── ExampleDataSyncStep.java
│   └── ExampleDataSyncProcessMetaDataProducer.java
└── liquibase/
    └── ExampleLiquibaseGenerator.java
```

## Key Characteristics

- **Table prefixing** - `shipping_country`, `billing_country`
- **Host configuration** - Backend and optional table prefix
- **Sync process** - Upsert by natural key
- **Liquibase generator** - Template-based, prefix-aware

## Host integration

```java
new ExampleDataQBitProducer()
   .withConfig(new ExampleDataQBitConfig().withBackendName("rdbms"))
   .produce(qInstance, "example-data");
```

The host must already define the backend. The example prefixes table names; adapting it for multiple instances also requires unique process and possible-value-source names and consistent references. See [Getting Started](docs/00-getting-started.md).

## Documentation

- [Getting Started](docs/00-getting-started.md)
- [Data QBit Architecture](docs/01-data-qbit-architecture.md)
- [Sync Process](docs/02-sync-process.md)
- [Liquibase Generation](docs/03-liquibase-generation.md)

## License

See [LICENSE](LICENSE) and [NOTICE](NOTICE).

## Build, install and use the QQQ 4.3 candidate

Use Java 21. Make sure Maven can resolve QQQ 4.3.0-RC.1 and qbit-build-parent 3.0.0-RC.1.
Run `mvn -B install` from the repository root to test and install the candidate locally.
Copy the example into a new project and give it a distinct Maven artifact ID, Java package and QBit identifier before combining it with other starters.

The release target is the Product tier of KofTwentyTwo standards 1.2.1. Certification is pending.
See [contribution guidelines](CONTRIBUTING.md) and [security reporting and support](SECURITY.md).
