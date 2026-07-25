# 백엔드 의존성 설계 지침

## 기본 방향

- `boot`는 필요한 `domain`, `data`, `infra`, `common`을 조합한다.
- `data`와 `infra`는 Domain Port 구현을 위해 `domain`에 의존할 수 있다.
- 컨텍스트별 `domain` 모듈은 `domain/shared-kernel`에 의존할 수 있다.
- `domain/shared-kernel`은 필요한 경우에만 `common/core`에 의존한다.

이 방향은 전체 레이어를 일괄 차단하는 규칙이 아니다. 각 의존성은 bounded context의 유비쿼터스 언어, 소유권과 실제 유스케이스를 기준으로 결정하고 해당 모듈의 `build.gradle.kts`에 명시한다. 컨텍스트 간 협력이 필요하면 공개 계약, Domain Event 또는 명시적인 Port 중 적절한 방식을 설계 문서와 ADR로 기록한다.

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

## 빌드

```bash
./gradlew clean
./gradlew check
```

`./gradlew check`와 `./gradlew clean`은 Gradle의 멀티 프로젝트 task selector로 모든 하위 프로젝트의 같은 이름 태스크를 실행한다. 루트에서 leaf 태스크를 직접 `dependsOn`으로 나열하지 않는다.

Gradle은 generic layer matrix로 의존성을 금지하지 않는다. 중요한 의존성 결정은 구현보다 먼저 해당 bounded context 문서와 ADR에 기록한다.
