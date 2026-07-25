# ADR-0002: 도메인 주도 설계와 모델 소유권

## 상태

승인됨

## 배경

제품을 계정, 커뮤니티, 방송, 스트리밍, 채팅으로 확장하면서 실행 애플리케이션과 비즈니스 경계를 구분할 필요가 생겼다. 당시 `data/core`를 엔티티 레이어로 보았지만, 이 방식은 영속성 모델이 비즈니스 모델을 주도하게 만들 수 있다.

## 결정

`domain`을 백엔드 최상위 영역으로 추가하고 바운디드 컨텍스트별 모듈을 둔다.

```text
be/domain
├─ shared-kernel
├─ identity
├─ community
├─ broadcast
├─ streaming
└─ chat
```

Domain Entity, Aggregate, Value Object, Domain Service, Domain Event, Repository Port는 `domain`이 소유한다. Domain Entity는 JPA, Spring Web, Redis, FFmpeg, AWS SDK에 의존하지 않는다.

`domain/shared-kernel`에는 컨텍스트 간에 합의한 최소 Domain Event 계약만 둔다. 컨텍스트별 Entity와 비즈니스 정책은 공유하지 않는다.

Persistence Entity와 Repository 구현은 `data`가 소유한다. Domain Entity와 Persistence Entity는 명시적으로 매핑한다.

```text
domain Repository Port
          ▲
          │ 구현
data Repository Adapter ── Persistence Entity ── Database
```

실행 경계와 도메인 경계는 일대일로 맞추지 않는다.

- `boot/platform`: Identity, Community, Broadcast, Chat 유스케이스 실행
- `boot/streaming`: Streaming 유스케이스 실행
- `boot/admin`: 각 컨텍스트의 운영 명령과 조회 모델 조합
- `boot/batch`: 종료 후 정리와 비동기 작업 조합

## 결과

- 비즈니스 규칙을 영속성 기술과 독립적으로 테스트할 수 있다.
- 도메인 모델과 Persistence Entity 사이 매핑 코드가 추가된다.
- 컨텍스트 사이 통신은 직접 모델 참조보다 명시적인 명령, 조회 계약, 도메인 이벤트를 사용한다.
- `data/data-rdb`는 전체 Entity 레이어가 아니라 공통 관계형 영속성 기반만 제공한다.
- Streaming 전용 상태는 `data/data-streaming`에서 영속화한다.

## 확장

다시보기가 필요해지면 `media`, 커뮤니티 구독이 필요해지면 `billing` 바운디드 컨텍스트를 추가한다. 외부 결제사의 모델은 `infra/payment`의 어댑터 뒤에 둔다.
