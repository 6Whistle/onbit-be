# 백엔드 컨벤션

## 기술 방향

백엔드는 Java 25와 Spring Boot 4.1.0을 사용한다. 빌드는 JDK 25 실행을 지원하는 Gradle 9.6.1 Wrapper로 재현한다.

저장소 루트를 독립 Gradle root로 사용한다. `settings.gradle.kts`, root `build.gradle.kts`, `gradle.properties`, Wrapper는 모두 저장소 루트에 두며 Gradle 명령도 이 위치에서 실행한다. Gradle project name은 `onbit`, Java Base Package는 `com.onbit`이다.

Java preview 기능은 사용하지 않는다. Virtual Thread는 전역 기본값으로 활성화하지 않고, 블로킹 I/O 중심 유스케이스에서 부하 테스트와 관측 결과를 근거로 실행 모듈별 채택 여부를 결정한다. FFmpeg 프로세스 실행처럼 CPU 또는 외부 프로세스 수가 병목인 작업은 별도 동시성 제한을 둔다.

## 모듈 구성 방식

멀티 모듈 백엔드로 시작한다. 초기부터 마이크로서비스로 분리하지 않지만, `boot` 애플리케이션은 필요할 때 독립 배포할 수 있는 경계를 유지한다.

## Gradle 설정 소유권

루트 `build.gradle.kts`는 모든 Java 하위 프로젝트가 공유하는 정책을 관리한다.

- Java 25 Toolchain
- Spring Boot Gradle Plugin 4.1.0 버전
- `SpringBootPlugin.BOM_COORDINATES` 기반 Spring Boot BOM
- Maven Central 저장소
- JUnit Jupiter와 JUnit Platform
- 프로젝트 버전

루트는 구체적인 leaf 모듈명을 열거하거나 모듈별 플러그인을 판정하지 않는다. Java 플러그인이 적용된 프로젝트에만 Toolchain, BOM, 테스트 규약을 구성한다.

중간 프로젝트는 자신의 하위 모듈 종류와 Gradle group을 관리한다. 레거시 `apply(plugin = "...")` 구문 대신 Gradle `PluginManager` API를 사용한다.

| 중간 프로젝트 | 하위 모듈에 적용하는 플러그인 | Group |
| --- | --- | --- |
| `boot` | `java`, `org.springframework.boot` | `com.onbit.boot` |
| `common` | `java-library` | `com.onbit.common` |
| `domain` | `java-library` | `com.onbit.domain` |
| `data` | `java-library` | `com.onbit.data` |
| `infra` | `java-library` | `com.onbit.infra` |

leaf `build.gradle.kts`는 해당 모듈만의 의존성과 설정을 관리한다. 모든 형제 모듈에 동일하게 필요한 플러그인을 leaf마다 반복하지 않는다.

별도의 script plugin, `buildSrc` 또는 `build-logic` 프로젝트는 두지 않는다.

## `boot` 모듈

`boot` 모듈은 독립 실행 가능한 애플리케이션이다. 필요한 `domain`, `data`, `infra`, `common` 모듈을 조합하고 런타임 설정과 진입점을 제공한다.

각 boot 애플리케이션의 `@SpringBootApplication` 진입점은 `com.onbit` 패키지에 둔다. Spring Boot의 기본 component scan이 `com.onbit` 아래의 애플리케이션, data, infra adapter를 탐색하게 하며 별도의 `scanBasePackages` 문자열은 선언하지 않는다.

공유 로직을 `boot`에 쌓아 두지 않는다. 여러 `boot` 모듈이 같은 로직을 사용한다면 그 책임이 `domain`, `data`, `infra` 또는 제한된 공유 모듈 중 어디에 속하는지 먼저 판단한다.

`boot/streaming`에는 스트리밍 WAS의 실행 책임과 유스케이스 조율을 둔다. FFmpeg 명령 실행이나 AWS API 호출 같은 기술 구현은 `infra`에 둔다.

## `domain` 모듈

`domain`은 프레임워크와 영속성 기술에 의존하지 않는 도메인 모델을 소유한다.

- Domain Entity와 Aggregate
- Value Object
- Domain Service
- Domain Event
- Repository와 외부 연동 Port 인터페이스

JPA 애노테이션, Spring Web 타입, FFmpeg 명령, AWS SDK 타입을 포함하지 않는다.

## `data` 모듈

`data`는 도메인 상태의 영속성 표현과 Repository 구현을 담당한다. Domain Entity와 Persistence Entity는 분리하고 명시적으로 매핑한다.

목적별 데이터 모듈은 각 실행 애플리케이션의 조회 및 저장 요구를 제공한다.

- `data-admin`
- `data-platform`
- `data-streaming`
- `data-batch`

`data/data-rdb`에는 공통 JPA 설정, Converter, Outbox 지원처럼 관계형 영속성 모듈에서 실제로 공유하는 기반만 둔다. `data/data-redis`에는 Redis 연결, 직렬화, Template, 공통 Key와 TTL 같은 도메인 독립 기술 기반만 둔다. 실제 저장 Adapter는 도메인을 아는 목적별 data 모듈에서 구현한다.

## `common` 모듈

`common/core`에는 의존성이 적고 광범위하게 재사용되는 코드만 둔다. Spring Web, 보안, 영속성, 인프라 또는 스트리밍 도메인 로직을 포함하지 않는다.

## `infra` 모듈

`infra` 모듈은 외부 시스템 또는 외부 프로세스와의 기술적 연동을 구현한다.

- `infra/aws`: S3, SQS 등 AWS 및 로컬 에뮬레이터 연동
- `infra/ffmpeg`: FFmpeg 프로세스 실행, 제어, 결과 해석

## 문서화

모듈 경계를 변경할 때는 `docs/be/module-boundaries.md`를 갱신하고 ADR이 필요한지 검토한다.
