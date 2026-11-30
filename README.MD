# pojo-tester

[![Maven Central](https://img.shields.io/maven-central/v/pl.pojo/pojo-tester?label=Maven%20Central)](https://central.sonatype.com/artifact/pl.pojo/pojo-tester)
[![Downloads](https://api.scarf.sh/v2/packages/Pojo/7179a6d7-df35-433f-ae8b-5f2260973c50/downloads-badge)](https://scarf.sh)
[![Commercial users](https://api.scarf.sh/v2/packages/Pojo/7179a6d7-df35-433f-ae8b-5f2260973c50/commercial-users-badge)](https://scarf.sh)

pojo-tester checks the methods a plain Java object is expected to get right: `equals`, `hashCode`, `toString`, getters, setters and constructors. One assertion replaces the hand-written cases that only repeat the fields.

Maintained again since November 2026, on the same coordinates and the same license. The bytecode is Java 8, and that bytecode is tested on Java 8, 11, 17, 21 and 25.

## Use it

`0.8.0` is the release. It is on Maven Central. The development line is `0.8.1-SNAPSHOT`, on the Central Portal snapshot repository.

### Gradle

```gradle
dependencies {
    testImplementation 'pl.pojo:pojo-tester:0.8.0'
}
```

### Maven

```xml
<dependency>
    <groupId>pl.pojo</groupId>
    <artifactId>pojo-tester</artifactId>
    <version>0.8.0</version>
    <scope>test</scope>
</dependency>
```

```java
import static pl.pojo.tester.api.assertion.Assertions.assertPojoMethodsFor;

assertPojoMethodsFor(Order.class).areWellImplemented();
```

The user guide is [docs/](docs/index.md). The [Javadoc](https://www.pojo.pl/pojo-tester/javadoc/) is the rendered API of the release. What changed is in the [changelog](CHANGELOG.md). [pojo.pl](https://www.pojo.pl/) is rebuilt from `master` by the Docs workflow.

## Build

`./gradlew build` compiles with `--release 8`, runs the unit tests and the integration tests, and builds the library, sources and Javadoc jars. Gradle needs JDK 17 or newer. The produced bytecode still runs on Java 8.

```bash
./gradlew build
./gradlew build -PtestJavaVersion=21
./gradlew pitest -PtestJavaVersion=21
```

`-PtestJavaVersion` accepts `8`, `11`, `17`, `21` or `25`. The default is `8`. On JDK 16 and newer the test task opens the `java.base` packages the library still reflects into.

| Task | What it runs |
| --- | --- |
| `build` | compile, unit tests, integration tests, jars |
| `test` | unit tests |
| `integrationTest` | integration tests |
| `pitest` | mutation tests of `pl.pojo.tester`, threshold 80% |
| `spotlessCheck` | formatting of files changed against `origin/master` |
| `spotbugsMain` | static analysis, report in `build/reports/spotbugs` |
| `jacocoTestReport` | merged unit and integration coverage |

CI runs `build` on Java 8, 11, 17, 21 and 25. Spotless, SpotBugs and PIT run on Java 21. Every job uses `ubuntu-latest`, and Gradle restores its dependency and build caches.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Changes go through a pull request. The license is [LGPL-3.0](LICENSE.MD).
