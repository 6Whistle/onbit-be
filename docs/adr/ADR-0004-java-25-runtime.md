# ADR-0004: Java 25 런타임 기준

## 상태

승인됨

## 배경

Backend Foundation은 Spring Boot 4.1.0 기반의 여러 실행 애플리케이션을 장기간 운영할 런타임 기준이 필요하다. Java 23은 비 LTS 릴리스이며, Virtual Thread는 Java 21에서 정식 기능이 되었고 `synchronized` 내부 pinning 개선은 Java 24에 반영되었다.

Gradle은 실행 JVM과 컴파일 toolchain의 호환 범위가 다르다. JDK 25에서 Gradle 자체를 실행하려면 Gradle 9.1.0 이상이 필요하므로 기존 계획의 Gradle 8.14 계열은 사용할 수 없다.

## 결정

- 컴파일 및 실행 기준을 Java 25 LTS로 고정한다.
- Gradle Wrapper는 Java 25 실행을 지원하는 안정판 9.6.1을 사용한다.
- Spring Boot는 4.1.0을 사용한다.
- Java preview 기능은 사용하지 않는다.
- Virtual Thread는 Foundation에서 전역 활성화하지 않는다.
- 블로킹 I/O 비중이 큰 유스케이스는 실행 모듈별 부하 테스트, DB 커넥션 풀, 타임아웃, 관측 결과를 함께 검토한 뒤 활성화한다.
- 스트리밍 및 배치의 FFmpeg 작업은 Virtual Thread와 별개로 프로세스 수와 CPU 사용량을 제한하는 전용 실행 정책을 둔다.

## 결과

- LTS 런타임을 사용하면서 Java 24까지의 Virtual Thread 런타임 개선을 포함한다.
- 빌드 JVM과 toolchain이 모두 Java 25로 일치한다.
- 단순한 전역 설정으로 동시성이 무제한 증가하는 것을 방지한다.
- Virtual Thread 도입 여부는 실제 Adapter와 부하 특성이 드러나는 수직 기능에서 결정한다.

## 참고

- Gradle Java 호환성: <https://docs.gradle.org/current/userguide/compatibility.html>
- Spring Boot 시스템 요구사항: <https://docs.spring.io/spring-boot/system-requirements.html>
- JEP 444 Virtual Threads: <https://openjdk.org/jeps/444>
- JEP 491 Synchronize Virtual Threads without Pinning: <https://openjdk.org/jeps/491>
