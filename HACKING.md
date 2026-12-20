# HACKING

## Build

Gradle 9 needs JDK 17 or later to run. The library itself is compiled to Java 8 bytecode.

    ./gradlew build

To run the tests on another JDK (CI does this for every LTS from 8 up):

    ./gradlew test -PtestJavaVersion=8 -Dorg.gradle.java.installations.paths=/path/to/jdk8

## Release Flow

Releases are driven by [tagpr](https://github.com/Songmu/tagpr) with the default `GITHUB_TOKEN`.

1. Every push to `master` makes tagpr open or update a release PR that bumps the version
   (tags are plain versions such as `1.0.15`, no `v` prefix) and updates `CHANGELOG.md`.
   Add the `tagpr:minor` or `tagpr:major` label to it for a bigger bump.
2. Merging the release PR makes tagpr push the tag and call `.github/workflows/release.yml`,
   which signs the artifacts, publishes them to Maven Central through the Central Portal
   (`./gradlew publishAndReleaseToMavenCentral`) and then creates the GitHub release.
3. If publishing fails, fix the cause and run the Release workflow by hand
   (Actions → Release → Run workflow) with the same tag.

The workflow needs these repository secrets:

| Secret | Value |
| ------ | ----- |
| `MAVEN_CENTRAL_USERNAME` | Central Portal user token (username part) |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal user token (password part) |
| `GPG_KEY_ID` | Signing key id |
| `GPG_PRIVATE_KEY` | ASCII-armored signing key (`gpg --export-secret-keys --armor <key id>`) |
| `GPG_PASSWORD` | Passphrase of the signing key |
