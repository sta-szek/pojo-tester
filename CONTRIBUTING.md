# Contributing

Thanks for helping with pojo-tester. The library is `pl.pojo:pojo-tester`, licensed under LGPL-3.0.

## Ground rules

- Open a pull request. Do not push to `master`.
- Write in English: issues, commits, and discussion.
- Keep the bytecode on Java 8. Gradle itself needs JDK 17 or newer.
- Add or update a test for a behavior change. `./gradlew build` runs the unit tests and the integration tests.
- Do not commit secrets, tokens, or signing keys.

## Build

```bash
./gradlew build
./gradlew build -PtestJavaVersion=21
./gradlew pitest -PtestJavaVersion=21
```

`-PtestJavaVersion` accepts `8`, `11`, `17`, `21`, or `25`. The default is `8`.

Format only the files you changed, against `origin/master`:

```bash
./gradlew spotlessApply -PtestJavaVersion=21
```

## Pull requests

- One change per pull request.
- Say what behavior changed and how a test covers it.
- A change that breaks an existing assertion needs an explicit note in the pull request. Do not weaken a check just to make a test pass.

## Publishing

Release is a maintainer workflow, not a user step. [`.github/workflows/release.yml`](.github/workflows/release.yml) publishes to the Central Portal after CI is green on `master`. A tag push does not publish anything.

| Step | Gate | Result |
| --- | --- | --- |
| Snapshot | review on `release-snapshot` | `./gradlew build`, then the `-SNAPSHOT` from `gradle.properties` |
| Release | review on `release-ga` | `./gradlew build`, then signed `X.Y.Z`, a GitHub release, and a pull request that sets `X.Y.(Z+1)-SNAPSHOT` |

`master` stays on a snapshot. The release version is passed as `-Pversion` and is not committed. Rejecting the second review leaves the snapshot published and does not release. A manual run has to start from `master`.

Secrets live on the environments. `CENTRAL_TOKEN` is a Portal user token. `SIGNING_KEY` and `SIGNING_PASSWORD` are only on `release-ga`. Snapshots are not signed. The public key is on `keyserver.ubuntu.com`, fingerprint `F564 25E1 7BEF D49B BEED DE09 E02F 42E4 2256 578C`.
