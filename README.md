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
context   바운디드 컨텍스트: identity, community, broadcast, streaming, chat
data      컨텍스트를 모르는 RDB·Redis 공용 기술 기반
query     소비자별 읽기 모델: platform, admin
infra     AWS, FFmpeg Adapter
common    의존성이 적은 최소 공유 타입
```

## 빌드

```bash
./gradlew clean
./gradlew check
```

제품 기획, 도메인 설계와 상세 계약 문서는 별도의 private 문서 저장소에서 관리한다. 이 저장소는 실행 가능한 백엔드 코드와 공개 개요만 소유한다.

## License

MIT License. 자세한 내용은 `LICENSE`를 확인한다.
