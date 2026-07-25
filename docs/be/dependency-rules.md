# 백엔드 의존성 규칙

## 허용 방향

- `boot`는 필요한 `domain`, `data`, `infra`, `common`을 조합한다.
- `data`와 `infra`는 Domain Port 구현을 위해 `domain`에 의존할 수 있다.
- 컨텍스트별 `domain` 모듈은 `domain/shared-kernel`에 의존할 수 있다.
- `domain/shared-kernel`은 필요한 경우에만 `common/core`에 의존한다.

## 금지 방향

- `domain`에서 `data`, `infra`, `boot`로의 의존
- `data`와 `infra`에서 `boot`로의 의존
- `boot` 모듈 사이의 project dependency
- `common`에서 `domain`, `data`, `infra`, `boot`로의 의존
- `domain/shared-kernel`을 제외한 컨텍스트 도메인 모듈 사이의 직접 의존

## Gradle 좌표

모든 모듈의 base group은 `com.onbit`이다. 하위 모듈은 layer 이름을 group suffix로 사용한다.

| Layer | Group 예시 |
| --- | --- |
| `boot` | `com.onbit.boot` |
| `domain` | `com.onbit.domain` |
| `data` | `com.onbit.data` |
| `infra` | `com.onbit.infra` |
| `common` | `com.onbit.common` |

이 규칙은 `boot/streaming`과 `domain/streaming`, `common/core`와 `data/core`처럼 leaf 이름이 같은 모듈의 component 좌표 충돌을 막는다.

## 검증

```bash
./gradlew clean
./gradlew verifyModuleBoundaries
./gradlew check
```

루트는 `gradle/module-boundaries.gradle.kts`를 적용한다. 이 스크립트는 프로젝트 의존성 그래프에서 source layer와 target layer를 판정하며 구체적인 leaf 모듈 목록을 열거하지 않는다. `domain/shared-kernel`은 컨텍스트 도메인 간 의존의 유일한 예약 예외다.

`check`는 `verifyModuleBoundaries`에 의존한다. 경계 태스크는 project dependency를 구성 단계에서 문자열 입력으로 변환하므로 configuration cache 저장과 재사용을 지원한다.

`./gradlew check`와 `./gradlew clean`은 Gradle의 멀티 프로젝트 task selector로 모든 하위 프로젝트의 같은 이름 태스크를 실행한다. 루트에서 leaf 태스크를 직접 `dependsOn`으로 나열하지 않는다.

경계를 변경하려면 구현보다 먼저 ADR과 이 문서를 갱신한다.
