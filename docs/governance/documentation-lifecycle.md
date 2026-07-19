# 문서 생명주기와 승인 게이트

## 목적

기획, 도메인, 백엔드 계약, 디자인, 구현이 서로 다른 언어로 흩어지지 않게 한다. 문서는 구현 결과를 뒤늦게 설명하는 자료가 아니라 다음 단계의 입력 계약이다.

## 전체 흐름

```mermaid
flowchart LR
    G0["G0 제품 명세"] --> G1["G1 도메인 설계"]
    G1 --> G2["G2 백엔드 계약"]
    G2 --> BE["G3 백엔드 구현·검증"]
    G2 --> DS["G4 디자인시스템·화면 디자인"]
    BE --> CT["Contract Test"]
    DS --> FE["프론트엔드 구현"]
    CT --> E2E["통합 E2E"]
    FE --> E2E
```

## G0: 제품 명세

필수 산출물:

- Feature Brief
- 사용자와 목표
- 정상·대체·실패 흐름
- 권한
- 완료 조건
- 현재 제외 범위

승인 조건:

- 해결할 문제가 한 문장으로 설명된다.
- 사용자가 완료하는 흐름과 실패 흐름이 구분된다.
- 다음 단계로 넘기지 않을 기능이 명시된다.

## G1: 도메인 설계

필수 산출물:

- Ubiquitous Language
- 컨텍스트 책임과 경계
- Use Case
- Aggregate, Entity, Value Object
- Command와 불변식
- 상태 전이
- Domain Event 카탈로그
- Domain Exception 카탈로그
- 컨텍스트 간 흐름

승인 조건:

- 모든 비즈니스 규칙에 `BR-<CONTEXT>-<SEQUENCE>` 식별자가 있다.
- Aggregate가 보호하는 불변식과 트랜잭션 경계가 설명된다.
- 이벤트의 발생 조건과 소비자가 명시된다.
- 예외가 기술 실패와 도메인 규칙 위반으로 구분된다.

G1 승인 전에는 Domain Entity, Domain Event, Domain Exception을 구현하지 않는다.

## G2: 백엔드 계약

필수 산출물:

- ERD 초안
- Domain Entity와 Persistence Entity 매핑
- Java API Contract Interface와 전용 DTO
- 코드에서 생성한 OpenAPI Snapshot
- AsyncAPI 계약
- Event Envelope
- 숫자 오류 코드 발급과 HTTP 상태 매핑
- 멱등성, 동시성, 트랜잭션 정책

승인 조건:

- 요청, 응답, 이벤트 Payload에 불명확한 필드가 없다.
- 생성된 OpenAPI Snapshot이 API Contract 코드와 일치한다.
- 오류 코드가 레지스트리에 발급되어 있다.
- 데이터 제약이 도메인 불변식과 충돌하지 않는다.
- 호환성 변경과 버전 정책이 설명된다.

G2 계약은 구현 과정에서 구체화할 수 있지만, 의미 변경은 문서와 Contract Test를 같은 변경 단위에서 갱신해야 한다.

## G3: 구현 및 검증

필수 검증:

- Aggregate 단위 테스트
- Domain Event 발생 조건 테스트
- Repository 계약 및 매핑 테스트
- HTTP·이벤트 Contract Test
- Adapter 통합 테스트
- 수직 사용자 흐름 E2E 테스트

완료 조건:

- G0 인수 조건이 테스트로 추적된다.
- G1 비즈니스 규칙 ID가 테스트에 연결된다.
- G2 계약과 실제 구현이 자동 검증된다.

## G4: 디자인과 프론트엔드

필수 산출물:

- 사용자 및 화면 흐름
- 디자인 원칙과 토큰
- 컴포넌트 명세
- 로딩, 빈 화면, 오류, 권한 없음 상태
- 접근성 및 반응형 규칙
- Storybook 또는 동등한 실행 가능한 컴포넌트 카탈로그

G2 승인 이후 백엔드 G3와 병렬로 진행할 수 있다. 화면은 OpenAPI와 오류 코드 레지스트리를 기준으로 상태를 설계한다.

## 변경 영향 순서

```text
Ubiquitous Language 변경
→ Context와 Use Case 검토
→ Aggregate·Event·Exception 검토
→ ERD·OpenAPI·AsyncAPI·오류 코드 검토
→ 디자인 문구·화면 상태 검토
→ Contract Test와 구현 검토
→ ADR 필요 여부 판단
```

## 호환성 규칙

- Domain Event type, event version, 오류 코드, API 필드는 계약으로 취급한다.
- 발급된 숫자 오류 코드는 다른 의미로 재사용하지 않는다.
- 삭제 또는 의미 변경이 필요한 계약은 새 버전을 추가하고 폐기 일정을 기록한다.
- 문서와 구현이 불일치하면 새 기능 구현을 중단하고 기준 문서를 먼저 정리한다.
