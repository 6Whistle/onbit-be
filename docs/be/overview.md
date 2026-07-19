# 백엔드 개요

## 목적

백엔드는 이 프로젝트의 중심이다. 라이브 스트리밍, 실시간 채팅, 데이터 접근, 클라우드와 유사한 인프라를 명확한 모듈 경계로 구성한다.

## 빌드 기준

- Gradle root: 저장소 루트
- Gradle project name: `onbit`
- Java 25 LTS
- Spring Boot 4.1.0
- Gradle Wrapper 9.6.1
- Base package: `com.onbit`

각 Gradle 모듈은 leaf 이름이 같아도 충돌하지 않도록 `com.onbit.<layer>` group을 사용한다. 예를 들어 `domain/streaming`은 `com.onbit.domain:streaming`, `boot/streaming`은 `com.onbit.boot:streaming` 좌표를 가진다.

## 상위 구조

```text
be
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
│  ├─ core
│  ├─ admin-data
│  ├─ platform-data
│  ├─ streaming-data
│  └─ batch-data
└─ infra
   ├─ aws
   ├─ redis
   └─ ffmpeg
```

## 실행 애플리케이션

- `boot/admin`: 운영자 기능, 모니터링, 제재 기능을 제공한다.
- `boot/platform`: 스트리머·시청자용 API, 라이브 방송 관리, 재생 정보, 실시간 채팅을 제공한다.
- `boot/streaming`: 송출 인입, 스트림 세션 검증, FFmpeg 작업 조율, HLS 생성과 배포를 담당한다.
- `boot/batch`: 비동기 정리, 방송 종료 후 미디어 처리, 예약 작업을 수행한다.

`boot/streaming`은 자체 WAS로 실행되고 독립 배포할 수 있는 런타임 단위다. FFmpeg 실행 자체와 AWS 연동 같은 기술 구현은 각각 `infra/ffmpeg`, `infra/aws`에 둔다.

## 핵심 원칙

- 처음에는 하나의 멀티 모듈 프로젝트로 시작하되 실행 애플리케이션 경계를 분명히 한다.
- `boot` 모듈은 실행과 조합을 담당하고 재사용 구현을 소유하지 않는다.
- Domain Entity와 비즈니스 규칙은 `domain`이 소유한다.
- Persistence Entity와 Repository 구현은 `data`에 두고 순수 도메인 모델과 분리한다.
- `common`은 의존성이 거의 없는 코드로 제한한다.
- 외부 시스템 및 프로세스 연동 구현은 엔티티 모듈 밖의 `infra`에 둔다.
- 루트 `check`가 `verifyModuleBoundaries`를 실행해 금지된 project dependency를 차단한다.
- 모든 Gradle 명령은 저장소 루트에서 실행한다.
