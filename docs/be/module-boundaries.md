# 백엔드 모듈 경계

## 목표 구조

```text
onbit-be
├─ settings.gradle.kts
├─ build.gradle.kts
├─ gradle.properties
├─ gradlew
├─ gradle/wrapper
├─ boot
│  ├─ admin
│  ├─ platform
│  ├─ streaming
│  └─ batch
├─ domain
│  ├─ shared-kernel
│  ├─ identity
│  ├─ community
│  ├─ broadcast
│  ├─ streaming
│  └─ chat
├─ common
│  └─ core
├─ data
│  ├─ data-rdb
│  ├─ data-redis
│  ├─ data-admin
│  ├─ data-platform
│  ├─ data-streaming
│  └─ data-batch
└─ infra
   ├─ aws
   └─ ffmpeg
```

## `boot`

독립 실행 가능한 애플리케이션을 둔다.

### `boot/platform`

- 스트리머와 시청자용 HTTP API
- 라이브 방송 생성, 시작, 종료 요청
- 시청용 재생 정보 제공
- WebSocket 기반 실시간 채팅
- 스트리밍 애플리케이션과의 계약을 통한 송출 상태 조회 및 제어

### `boot/streaming`

- 스트리밍 WAS 시작과 런타임 설정
- 송출 인입 연결 처리
- 스트림 키 및 라이브 세션 검증
- FFmpeg 작업 시작, 감시, 종료 조율
- HLS 플레이리스트와 세그먼트 생성 흐름 관리
- 미디어 저장소 업로드 및 제공 상태 관리
- 스트림 상태 이벤트 발행

### `boot/admin`

- 운영자용 API
- 라이브 방송 상태 조회
- 방송 강제 종료와 채팅 제재
- 운영 및 장애 확인 기능

### `boot/batch`

- 만료된 미디어와 세션 정리
- 방송 종료 후 후처리
- 예약 작업 및 큐 소비
- 향후 VOD 전환 작업

### 공통 책임

- 애플리케이션 진입점
- API, WebSocket, 작업 또는 인입 엔드포인트
- 하위 모듈 조합
- 요청, 명령, 이벤트, 작업의 유스케이스 조율

## `domain`

제품의 언어와 비즈니스 규칙을 바운디드 컨텍스트별로 둔다.

초기 모듈:

- `shared-kernel`: 컨텍스트 간에 합의한 최소 Domain Event 계약
- `identity`: 계정, 로그인 식별자, 검증, 세션
- `community`: 커뮤니티, 멤버십, 초대, 가입 요청
- `broadcast`: 방송 일정, 생명주기, 호스트, 게스트 초대
- `streaming`: 송출 세션, 인입 방식, 처리 상태
- `chat`: 채팅방, 참여자, 메시지, 제재

책임:

- Domain Entity와 Aggregate의 불변식 보호
- Value Object와 Domain Service 제공
- Domain Event 발행
- Repository 및 외부 기능에 대한 Port 정의

도메인 모듈은 특정 `boot`, JPA, Redis, FFmpeg, AWS SDK에 의존하지 않는다.

`shared-kernel`에는 `DomainEvent`처럼 모든 컨텍스트가 동일하게 사용해야 하는 최소 계약만 둔다. 특정 컨텍스트의 Entity, 상태, 정책은 공유하지 않는다.

## `common`

의존성이 거의 없는 최소한의 공유 코드를 둔다.

초기 모듈:

- `core`

책임:

- 의존성이 적은 공유 타입
- 범용 식별자
- 시간 추상화
- 최소한의 공통 오류 계약

## `data`

영속성 기술과 조회 목적별 구현 모듈을 둔다.

초기 모듈:

- `data-rdb`
- `data-redis`
- `data-admin`
- `data-platform`
- `data-streaming`
- `data-batch`

책임:

- `data-rdb`: 공통 JPA 설정, Converter, Outbox 같은 최소 관계형 영속성 기반
- `data-redis`: Redis 연결, 직렬화, Template, 공통 Key와 TTL 같은 도메인 독립 기술 기반
- `data-admin`: 운영 및 관리용 Projection과 조회
- `data-platform`: Identity, Community, Broadcast, Chat의 RDB 및 Redis 저장 Adapter 구현
- `data-streaming`: Streaming의 Persistence Entity와 Repository 구현
- `data-batch`: 배치 처리용 Projection과 조회

## `infra`

외부 시스템과 저수준 기술 연동을 둔다. 자체 실행되는 WAS는 이 영역에 포함하지 않는다.

초기 모듈:

- `aws`
- `ffmpeg`

책임:

- `aws`: AWS 호환 로컬 서비스와 실제 AWS 서비스 연동
- `ffmpeg`: FFmpeg 프로세스 실행과 제어

## 의존성 원칙

- `boot`는 필요한 도메인과 어댑터를 조합한다.
- `domain`은 `boot`, `data`, `infra`에 의존하지 않는다.
- `data`, `infra`, `common`은 특정 `boot` 모듈에 의존하지 않는다.
- `data`와 `infra`는 `domain`이 정의한 Port를 구현할 수 있다.
- `boot/platform`과 `boot/streaming` 사이의 통신은 명시적인 API 또는 이벤트 계약으로 구성한다.
- FFmpeg 및 AWS 기술 세부 사항은 `boot/streaming`의 유스케이스 코드 밖으로 격리한다.
- 같은 leaf 이름을 갖는 모듈의 Gradle 좌표 충돌을 막기 위해 layer별 group을 사용한다.

자동 검증 규칙과 명령은 `docs/be/dependency-rules.md`를 따른다.
