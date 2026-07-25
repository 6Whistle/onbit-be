# ADR-0007: 계층형 Gradle 공통 설정

## 상태

승인됨

## 배경

초기 루트 `build.gradle.kts`는 Java Toolchain, Spring Boot BOM, 테스트 설정뿐 아니라 leaf 모듈 선별까지 함께 관리했다. 이 구조는 공통 정책의 기준점을 제공했지만 루트가 모듈 경로 깊이와 하위 태스크를 직접 알아야 했다.

공통 Java와 Spring 정책은 루트에서 일관되게 관리해야 한다. 반면 `boot`, `domain`, `data`, `infra`, `common`은 자신의 하위 모듈이 어떤 종류의 Gradle 프로젝트인지 표현할 수 있는 중간 프로젝트다.

## 결정

- 루트는 Java 25, Spring Boot 4.1.0, Spring Boot BOM, 저장소, JUnit, 프로젝트 버전을 관리한다.
- Spring Boot 플러그인은 루트에서 `apply false`로 버전을 고정한다.
- BOM은 Gradle native platform과 `SpringBootPlugin.BOM_COORDINATES`를 사용한다.
- 루트 공통 설정은 Java 플러그인이 적용된 하위 프로젝트에만 반응한다.
- `boot`, `domain`, `data`, `infra`, `common` 중간 프로젝트가 `PluginManager` API로 하위 프로젝트의 플러그인과 layer group을 관리한다.
- leaf 빌드 파일은 모듈 고유 의존성과 설정만 관리한다.
- generic layer matrix에 기반한 모듈 의존성 차단 태스크는 두지 않는다.
- 외부 script plugin은 적용하지 않는다.
- 별도의 `buildSrc` 또는 `build-logic` 프로젝트는 추가하지 않는다.

## 결과

- Java와 Spring 의존성 정책은 루트에서 한 번만 정의된다.
- 루트는 구체적인 leaf 모듈 목록과 하위 `check`, `clean` 태스크를 알지 않는다.
- 중간 프로젝트가 레이어별 Gradle 의미를 드러낸다.
- leaf 빌드 파일의 반복적인 플러그인 선언이 제거된다.
- 레거시 `apply(plugin = "...")`와 `apply(from = "...")` 구문을 사용하지 않는다.
- 의존성은 각 bounded context의 설계와 leaf 빌드 파일에서 명시적으로 관리한다.
- 중간 프로젝트의 `subprojects` 설정은 Gradle의 cross-project configuration을 사용한다. 현재 프로젝트 규모와 명시적인 레이어 계층에서는 단순성을 우선하며, Isolated Projects 도입 시 재검토한다.

## 대안

- 루트에서 leaf 모듈을 경로 깊이로 선별: 파일 수는 적지만 루트가 모듈 구조와 태스크를 과도하게 안다.
- leaf마다 플러그인 반복 선언: 프로젝트 격리는 높지만 동일 레이어의 설정이 중복된다.
- generic layer matrix 검증: 단순한 위반은 자동 차단하지만 실제 bounded context 관계를 과도하게 제한한다.
- `buildSrc`: 공통 빌드 로직을 캡슐화하지만 별도의 특수 빌드를 추가한다.
- `build-logic` included build: 테스트성과 격리는 높지만 현재 규모에 비해 별도 빌드 구조가 과하다.
