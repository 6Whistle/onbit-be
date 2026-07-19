# 백엔드 에이전트 문서 라우팅

이 저장소는 Onbit의 public 백엔드 저장소다. 제품 기획 원본이 없어도 코드와 함께 공개된 승인 문서만으로 작업할 수 있어야 한다.

## 항상 먼저 읽을 문서

1. `docs/context/project-overview.md`
2. `docs/be/overview.md`
3. `docs/be/conventions.md`
4. `docs/be/module-boundaries.md`
5. `docs/be/dependency-rules.md`
6. `docs/conventions/common.md`
7. `docs/conventions/testing.md`

## 작업별 문서

- 스트리밍 파이프라인: `docs/be/streaming-pipeline.md`
- 데이터와 엔티티: `docs/be/data-model.md`, `docs/adr/ADR-0002-domain-driven-design.md`
- 도메인: `docs/domain/<context>/`
- HTTP·이벤트·오류 계약: `docs/contracts/`
- 장기 구조 결정: `docs/adr/`

해당 컨텍스트의 승인 문서가 없다면 `docs/templates/`를 사용해 명세를 먼저 작성한다. 승인 전에는 Domain Entity, Domain Event와 Domain Exception을 구현하지 않는다.

## 작업 원칙

- Gradle 명령은 저장소 루트에서 `./gradlew`로 실행한다.
- `common`에 프레임워크 또는 도메인 전용 코드를 추가하지 않는다.
- 모듈 경계 변경은 ADR과 백엔드 문서를 코드보다 먼저 갱신한다.
- private sibling 저장소나 로컬 절대 경로에 의존하지 않는다.
