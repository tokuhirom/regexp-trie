# HACKING

## Build

Gradle 9 needs JDK 17 or later to run. The library itself is compiled to Java 8 bytecode.

    ./gradlew build

To run the tests on another JDK (CI does this for every LTS from 8 up):

    ./gradlew test -PtestJavaVersion=8 -Dorg.gradle.java.installations.paths=/path/to/jdk8

## Release Flow

1. Create and publish a GitHub release whose tag is the new version (e.g. `1.0.15`, no `v` prefix).
2. `.github/workflows/release.yml` builds the artifacts with that version, signs them and
   publishes them to Maven Central through the Central Portal
   (`./gradlew publishAndReleaseToMavenCentral`).

The workflow needs these repository secrets:

| Secret | Value |
| ------ | ----- |
| `MAVEN_CENTRAL_USERNAME` | Central Portal user token (username part) |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal user token (password part) |
| `GPG_KEY_ID` | Signing key id |
| `GPG_PRIVATE_KEY` | ASCII-armored signing key (`gpg --export-secret-keys --armor <key id>`) |
| `GPG_PASSWORD` | Passphrase of the signing key |
