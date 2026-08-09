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
- `context/*`는 하나의 Bounded Context를 구현하며 다른 프로젝트 영역인 `boot`, `data`, `query`, `infra`에 의존하지 않는다.
- Context 내부 의존은 `application → model`, `application → port`, `persistence → port/model` 방향을 따른다. `model`과 `application`은 `persistence` 구현을 참조하지 않는다.
- `boot`는 실행과 조합을 담당하고 재사용 구현을 소유하지 않는다.
- private sibling 저장소나 로컬 절대 경로를 빌드와 코드에서 참조하지 않는다.
- 공개 저장소에는 private 문서의 복사본을 추가하지 않는다.

## GitHub 변경 작업

- Commit, Push, Pull Request, Label, Review, Merge와 Hotfix 작업에서는 개인 전역 Skill `github-change-workflow`를 우선 사용한다.
- Commit 제목은 `docs`, `feat`, `update`, `refactor`, `chore`, `fix`, `hotfix`, `deploy` 중 하나를 사용해 `{type}: {message}` 형식으로 작성한다.
- PR 제목에는 주요 Type 한 개 또는 두 개를 대문자로 표시한다. 예: `[REFACTOR][DOCS] Bounded Context 구조 정리`.
- PR 제목의 Type과 동일한 Label을 지정하고 Assignee는 `6Whistle`, Reviewer는 지원되는 경우 GitHub Copilot으로 설정한다.
- 기본 병합 방식은 작업 Commit을 보존하는 일반 Merge Commit이다. Merge Commit 제목은 `{PR title} (#{PR number})` 형식을 사용한다.
- Hotfix도 긴급 PR을 원칙으로 하며 운영 장애로 인한 `main` 직접 반영은 사용자가 명시적으로 승인한 경우에만 수행한다.
- Commit, Push, PR 생성, Merge와 브랜치 삭제는 사용자의 현재 요청이 허용한 범위에서만 수행한다.
