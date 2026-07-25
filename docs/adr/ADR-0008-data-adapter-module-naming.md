# ADR-0008: 데이터 어댑터 모듈 명명과 Redis 소유권

## 상태

승인됨

## 배경

기존 `data/core`, `platform-data`와 같은 이름은 공통 기반과 목적별 Adapter의 명명 방향이 달랐다. `infra/redis`는 Redis를 외부 기술로만 분류했지만, 현재 사용 목적은 인증 검증 챌린지, 세션, 캐시와 같은 데이터 상태 관리에 가깝다.

## 결정

- `data` 하위 모듈은 모두 `data-*` 접두사로 명명한다.
- 관계형 영속성 공통 기반은 `data/data-rdb`가 소유한다.
- AWS RDS에 종속되지 않도록 `rds`가 아니라 `rdb`를 사용한다.
- Redis 연결, 직렬화, Template, 공통 Key와 TTL 같은 기술 기반은 `data/data-redis`가 소유한다.
- 도메인별 Redis 저장 Adapter는 해당 도메인을 아는 목적별 data 모듈이 구현한다.
- 목적별 Adapter는 `data-admin`, `data-platform`, `data-streaming`, `data-batch`로 명명한다.
- Redis Pub/Sub을 일반 메시징 전송 수단으로 사용할 경우 `data-redis`에 자동으로 포함하지 않고 별도 책임 분리를 검토한다.

## 결과

- Gradle project path와 물리 디렉터리 이름이 `:data:data-*` 형식으로 일치한다.
- 데이터 모듈을 목록에서 쉽게 식별할 수 있다.
- 관계형 데이터베이스 배포 대상을 AWS RDS로 제한하지 않는다.
- Redis 기술 기반과 도메인별 저장 Adapter, 향후 메시징 책임을 구분할 수 있다.
