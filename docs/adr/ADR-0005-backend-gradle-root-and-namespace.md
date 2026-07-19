# ADR-0005: 백엔드 Gradle Root와 Onbit Namespace

## 상태

일부 대체됨 (`ADR-0006`)

## 배경

저장소 루트는 제품 문서, 백엔드, 프론트엔드를 함께 담는다. Gradle 설정과 Wrapper가 저장소 루트에 있으면 전체 저장소가 백엔드 빌드에 종속된 것처럼 보이고 `be`, `fe`, `docs`의 경계가 흐려진다.

프로젝트명이 Onbit으로 확정되었지만 초기 Backend Foundation은 Java package와 Gradle group으로 `io.github.junhwei.streaming`을 사용했다. 제품명과 기술 식별자를 일치시킬 필요가 있다.

## 결정

- `be/`를 독립 Backend Gradle root로 사용한다.
- `settings.gradle.kts`, root `build.gradle.kts`, `gradle.properties`, Gradle Wrapper를 `be/`에 둔다.
- 저장소 루트에는 Gradle Wrapper나 위임 스크립트를 두지 않는다.
- Gradle root project name은 `onbit`이다.
- Java Base Package는 `com.onbit`이다.
- Gradle group은 layer별로 `com.onbit.<layer>`를 사용한다.
- Gradle project path와 모듈 디렉터리는 기존 경계를 유지한다.

## 결과

- 백엔드는 `be/`만으로 빌드하고 실행할 수 있다.
- Gradle 명령은 `be/`에서 실행해야 한다.
- 저장소 루트는 특정 구현 도구에 종속되지 않는다.
- Java 소스 경로와 component scan 기준이 `com/onbit` 및 `com.onbit`으로 통일된다.
- `boot/streaming`과 `domain/streaming`처럼 이름이 같은 모듈은 서로 다른 layer group을 유지한다.

## 대안

- 루트 Wrapper에서 `be/`로 위임: 명령은 짧지만 빌드 경계가 다시 저장소 루트로 노출된다.
- 저장소 루트 통합 Gradle build: 프론트엔드까지 Gradle로 통합할 때 유효하지만 현재 범위에는 불필요하다.
