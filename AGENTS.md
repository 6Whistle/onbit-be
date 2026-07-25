# 백엔드 에이전트 라우팅

이 저장소는 Onbit의 public 백엔드 코드 원본이다. 제품 기획, 도메인 설계와 상세 계약 문서를 복제하지 않는다.

## 항상 먼저 읽을 파일

1. `README.md`
2. `settings.gradle.kts`
3. root `build.gradle.kts`
4. 대상 중간 프로젝트와 leaf의 `build.gradle.kts`
5. 대상 모듈의 코드와 테스트

## 설계 입력

제품 의미와 승인 상태의 원본은 별도의 private 문서 저장소가 소유한다. 도메인 동작이나 공개 계약을 변경하는 작업에는 승인된 명세가 입력으로 제공되어야 한다. 입력이 없다면 새로운 비즈니스 규칙, Domain Event, Domain Exception 또는 API 의미를 추측해 구현하지 않는다.

## 작업 원칙

- Gradle 명령은 저장소 루트에서 `./gradlew`로 실행한다.
- `common`에 프레임워크 또는 도메인 전용 코드를 추가하지 않는다.
- `domain`은 Spring, JPA, Redis, FFmpeg와 AWS SDK에 의존하지 않는다.
- `boot`는 실행과 조합을 담당하고 재사용 구현을 소유하지 않는다.
- private sibling 저장소나 로컬 절대 경로를 빌드와 코드에서 참조하지 않는다.
- 공개 저장소에는 private 문서의 복사본을 추가하지 않는다.
