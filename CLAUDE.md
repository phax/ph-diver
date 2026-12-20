# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

ph-diver (Philip Helger Digitally Versioned Resources) is a Java library providing access to versioned resources across multiple storage backends: in-memory, local file system, HTTP, and AWS S3. Collaboration with ecosio: every module uses the licence header "Copyright (C) 2023-2026 Philip Helger & ecosio" (`src/etc/license-template.txt` in the root and in some modules; keep them identical), as allowed by the exception in meta ADR-0012.

## Build Commands

```bash
# Full build with tests
mvn clean install

# Build without tests
mvn clean install -DskipTests

# Run all tests
mvn clean test

# Run a single test class
mvn test -pl ph-diver-api -Dtest=DVRCoordinateTest

# Run a single test method
mvn test -pl ph-diver-api -Dtest=DVRCoordinateTest#testBasic
```

## Module Structure

```
ph-diver-bom          → Maven BOM with the versions of all ph-diver artefacts (no dependencies on the other modules)
ph-diver-api          → Core API: DVRCoordinate, DVRVersion, DVRPseudoVersion
ph-diver-repo         → Repository abstraction + in-memory/local-FS implementations + JAXB-generated ToC classes
ph-diver-repo-config  → XML repository configuration (urn:fdc:com:helger:diver:repoconfig:v1.0) + storage factories
ph-diver-repo-http    → HTTP repository implementation + RepoStorageFactoryHttp (uses ph-httpclient, Jetty for tests)
ph-diver-repo-s3      → AWS S3 repository implementation + RepoStorageFactoryS3
```

Dependencies flow left-to-right: `api` <- `repo` <- `repo-config` <- `repo-http` / `repo-s3`. ph-diver must not depend on phive or ph-scuba (they depend on ph-diver).

## Architecture

**Core concept:** A `DVRCoordinate` (groupID:artifactID:version[:classifier]) identifies any versioned artefact. Repositories store and retrieve artefacts by coordinate. `DVRGroupArtifact` (since 4.6.0) holds only groupID and artifactID and creates a `DVRCoordinate` via `getWithVersion`; `IDVRCoordinate` extends `IDVRGroupArtifact`.

**Repository layer:**
- `IRepoStorageBase` -> `IRepoStorage` -> `IRepoStorageWithToc` (interface hierarchy)
- `AbstractRepoStorage` / `AbstractRepoStorageWithToc` (base implementations)
- Concrete: `RepoStorageInMemory`, `RepoStorageLocalFileSystem`, `RepoStorageHttp`, `RepoStorageS3`
- `RepoStorageChain` composes multiple repositories into a chain
- Each item is stored with a hex-encoded SHA-256 sidecar (`<path>.sha256`). `read` verifies it if `isVerifyHashOnRead`; `readHashValue` (since 4.5.0) reads only the decoded sidecar, without the content

**Pseudo-versions:** `oldest`, `latest`, `latest-release` are resolved at runtime via SPI (`IDVRPseudoVersionRegistrarSPI`).

**Repository configuration:** `RepoStorageConfigReader` reads the XML into a `RepoStorageConfig` (list of `RepoStorageDefinition`); `createAllRepoStorages` uses the `IRepoStorageFactory` registered per type in `RepoStorageFactoryRegistry` (default: `RepoStorageFactoryLocalFileSystem`, type `localfs`, property `basedir`) and initialises the top-level ToC service. Factories are registered explicitly, not via SPI. Since 4.4.0 there are `RepoStorageFactoryHttp` (type `http`) and `RepoStorageFactoryS3` (type `aws-s3`); shared property checks live in `RepoStorageFactoryHelper`. Secrets are never in the config: only ph-config keys (`password-key`, `bearertoken-key`, resolved via the `IConfig` passed to `RepoStorageFactoryHttp`, default `ConfigFactory.getDefaultConfig ()`) or the AWS credential chain / `profile`. Network URLs require `https://` unless `allow-insecure=true`. Factory-created storages own their client and implement `AutoCloseable`; `ConfiguredRepoStorage.close ()` closes them. `RepoStorageHttp` applies its customizers to HEAD (existence check) as well as GET/PUT/DELETE - authentication must be set on all four.

**JAXB code generation:** `ph-diver-repo` and `ph-diver-repo-config` generate Java classes from XSD schemas in `src/main/resources/schemas/` using the `ph-jaxb-plugin`. New XML namespace URIs must start with `urn:fdc:`.

## Testing

- JUnit 4 (`@Test` from `org.junit.Test`)
- Helper: `com.helger.unittest.support.TestHelper` for equals/hashCode contract testing
- HTTP tests use embedded Jetty

## Forbidden APIs

The root `pom.xml` activates the `forbiddenapis` plugin (signatures from `ph-forbidden-apis`) for all modules, so banned JDK APIs (`String#replace`, `java.util.Properties`, `ByteArrayOutputStream`, `System.out`, ...) fail the build. Use the ph-commons replacements (`StringReplace`, `NonBlocking*`, ...).

## CI

GitHub Actions runs on every push, testing against Java 17, 21, and 25. Snapshot deployment to Maven Central happens only on Java 17 builds.

## Runtime Version

The library version is available at runtime via `com.helger.diver.CDiverVersion.BUILD_VERSION` (and `BUILD_TIMESTAMP`), read via `BuildVersionInfo` (ph-commons 12.9.2+) from `ph-diver-api/src/main/resources/ph-diver-version.properties`. That file is filtered by Maven (`${project.version}`, `${maven.build.timestamp}`); `ph-diver-api/pom.xml` filters all `*.properties` resources, so do not add `.properties` files there containing `${...}` or `@...@` that must stay literal.
