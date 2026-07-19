# 백엔드 계약 안내

## 계약 종류

- `http/platform-openapi.yaml`: `boot/platform` 계약 코드에서 생성한 HTTP Snapshot
- `http/admin-openapi.yaml`: `boot/admin` 계약 코드에서 생성한 HTTP Snapshot
- `events/asyncapi.yaml`: 비동기 이벤트 Channel과 Payload의 실행 가능한 기준
- `events/event-envelope.md`: 이벤트 공통 메타데이터 정책
- `errors/error-code-policy.md`: 숫자 오류 코드 체계
- `errors/error-codes.md`: 발급된 코드의 전체 레지스트리
- `errors/http-mapping.md`: Exception, 오류 코드, HTTP 상태 매핑

OpenAPI와 AsyncAPI 파일은 첫 G2 계약을 작성할 때 생성한다. 의미 없는 빈 계약 파일은 미리 만들지 않는다.

HTTP 계약의 원천은 각 `boot` 모듈의 Java API Contract Interface와 전용 DTO다. OpenAPI Snapshot은 코드에서 생성하며 직접 수정하지 않는다. 자세한 결정은 `docs/adr/ADR-0003-code-first-openapi-contract.md`를 따른다.

## 변경 규칙

- Markdown은 결정의 이유와 운영 정책을 설명한다.
- Java API Contract와 생성된 OpenAPI Snapshot은 함께 HTTP Contract Test의 기준이다.
- API 필드 삭제, Event Payload 의미 변경, 오류 코드 재사용은 금지한다.
- 호환되지 않는 변경은 새 버전을 추가하고 폐기 일정을 기록한다.
