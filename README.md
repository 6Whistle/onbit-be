# Onbit Backend

작은 커뮤니티가 라이브 영상과 실시간 채팅으로 온기를 나누는 Onbit의 백엔드다. 라이브 스트리밍 파이프라인, 실시간 채팅, DDD 모듈 경계와 AWS에 가까운 로컬 배포 경험을 중심으로 개발한다.

## 기술 기준

- Java 25 LTS
- Spring Boot 4.1.0
- Gradle 9.6.1
- Base Package `com.onbit`

## 모듈 구조

```text
boot      실행 애플리케이션: platform, streaming, admin, batch
domain    바운디드 컨텍스트: identity, community, broadcast, streaming, chat
data      Persistence Entity와 Repository Adapter
infra     AWS, Redis, FFmpeg Adapter
common    의존성이 적은 최소 공유 타입
```

## 빌드

```bash
./gradlew clean
./gradlew check
./gradlew verifyModuleBoundaries
```

백엔드 아키텍처는 `docs/be/overview.md`, 모듈 규칙은 `docs/be/module-boundaries.md`, 공개 계약은 `docs/contracts/README.md`를 기준으로 한다.

## License

MIT License. 자세한 내용은 `LICENSE`를 확인한다.
