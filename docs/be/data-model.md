# 데이터 모델

## 목적

DDD 관점의 도메인 모델과 영속성 모델의 관계를 정의한다. 확정된 데이터베이스 스키마는 아니다.

## 모델 소유권

Domain Entity는 `be/domain/*`에 둔다. 식별자, 상태, 상태 전이, 비즈니스 불변식을 소유하며 JPA에 의존하지 않는다.

초기 Aggregate 후보:

- `identity`: `Account`, `VerificationChallenge`, `Session`
- `community`: `Community`, `Membership`, `CommunityInvitation`, `JoinRequest`
- `broadcast`: `Broadcast`, `GuestInvitation`
- `streaming`: `StreamSession`
- `chat`: `ChatRoom`, `ChatParticipant`, `ChatRestriction`

`ChatMessage`와 `StreamArtifact`처럼 양이 빠르게 증가하는 데이터는 큰 Aggregate 컬렉션으로 관리하지 않는다. 독립 저장 모델 또는 이벤트성 기록으로 다룬다.

## 영속성 모델

Persistence Entity는 `be/data/*`에 둔다. 테이블 관계, 인덱스, ORM 매핑, 낙관적 잠금 같은 저장 기술을 표현한다.

- `data/data-platform`: Identity, Community, Broadcast, Chat의 RDB 및 Redis 저장 Adapter
- `data/data-streaming`: StreamSession과 스트리밍 작업 상태 저장 모델
- `data/data-admin`: 운영 조회를 위한 Projection
- `data/data-batch`: 정리 및 후처리 조회를 위한 Projection
- `data/data-rdb`: 공통 JPA 설정, Converter, Outbox 같은 최소 관계형 기반
- `data/data-redis`: 도메인 독립 Redis 설정과 공통 기술 기반

## Repository 원칙

- Repository 인터페이스는 해당 `domain` 모듈에 둔다.
- Repository 구현은 해당 `data` 모듈에 둔다.
- Domain Entity와 Persistence Entity 사이 변환을 명시적으로 구현한다.
- 조회 전용 요구는 Aggregate를 억지로 복원하지 않고 Projection으로 처리할 수 있다.

## 핵심 불변식 후보

- 커뮤니티에는 최소 한 명의 `OWNER`가 존재한다.
- 승인된 멤버만 커뮤니티 내부 기능에 접근한다.
- 방송 권한을 가진 멤버만 호스트가 될 수 있다.
- MVP에서는 커뮤니티당 활성 방송이 최대 하나다.
- 실제 송출 준비가 확인되어야 방송이 `LIVE`가 된다.
- 종료된 방송은 다시 시작할 수 없다.
- 만료되거나 폐기된 게스트 초대로 입장할 수 없다.

커뮤니티당 활성 방송 하나와 같은 여러 Aggregate에 걸친 규칙은 Domain Service, Repository 조회, 데이터베이스 제약을 함께 사용해 경쟁 상태까지 방어한다.
