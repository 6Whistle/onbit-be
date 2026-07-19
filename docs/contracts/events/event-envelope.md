# Event Envelope 정책

## Domain Event와 Integration Event

- Domain Event는 한 컨텍스트 내부에서 발생한 비즈니스 사실이다.
- Integration Event는 다른 컨텍스트나 프로세스에 공개하는 계약이다.
- Domain Entity나 Persistence Entity를 Integration Event Payload에 직접 넣지 않는다.
- Application 경계에서 필요한 최소 Payload로 변환한다.

## 공통 필드

| 필드 | 타입 | 설명 |
| --- | --- | --- |
| `eventId` | UUID | 이벤트의 전역 고유 식별자 |
| `eventType` | String | `broadcast.started` 형식의 안정적인 타입 |
| `eventVersion` | Integer | Payload 계약 버전 |
| `aggregateType` | String | 이벤트를 발생시킨 Aggregate 종류 |
| `aggregateId` | String | Aggregate 식별자 |
| `occurredAt` | ISO-8601 Instant | 비즈니스 사실이 발생한 시각 |
| `correlationId` | UUID | 하나의 사용자 또는 시스템 흐름 추적 ID |
| `causationId` | UUID | 직접 원인이 된 Command 또는 Event ID |
| `producer` | String | 이벤트를 발행한 컨텍스트 |
| `payload` | Object | 버전이 관리되는 이벤트 데이터 |

## 이벤트 카탈로그 필수 항목

- Event Type과 Version
- Producer와 Consumer
- 발생 Command와 비즈니스 규칙 ID
- Payload Schema
- Ordering Key
- 중복 소비 식별 방식
- 재시도와 Dead Letter 정책
- 개인정보 포함 여부
- 보존 기간

이벤트 이름은 `BroadcastStarted`, `MembershipApproved`처럼 이미 발생한 사실을 과거형으로 표현한다.
