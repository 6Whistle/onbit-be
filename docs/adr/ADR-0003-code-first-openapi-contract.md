# ADR-0003: 코드 기반 OpenAPI 계약

## 상태

승인됨

## 배경

Identity G2에서 HTTP 계약을 OpenAPI YAML로 직접 작성하면 Java Request·Response 타입, Bean Validation, Spring MVC Mapping과 같은 정보를 두 곳에서 반복 관리하게 된다. 수동 YAML이 구현과 달라지면 문서 승인 게이트와 Contract Test의 신뢰성이 낮아진다.

동시에 Controller 구현에서 우연히 생성되는 문서만 사용하면 구현 전에 계약을 검토하는 G2의 목적을 지킬 수 없다. 실행 애플리케이션도 `boot/platform`과 `boot/admin`으로 분리되어 있으므로 하나의 OpenAPI 파일에 두 배포 경계의 API를 합치면 안 된다.

## 결정

HTTP 계약의 원천은 각 `boot` 모듈이 소유하는 Java API Contract Interface와 전용 Request·Response DTO로 둔다.

```text
API Contract Interface + DTO + Validation/OpenAPI Annotation
                              ↓
               test 전용 Stub Controller로 문서 생성
                              ↓
       platform-openapi.yaml / admin-openapi.yaml Snapshot
                              ↓
              G3 Controller가 같은 Interface 구현
```

- `boot/platform`은 Platform API Contract와 Snapshot을 소유한다.
- `boot/admin`은 Admin API Contract와 Snapshot을 소유한다.
- G2에서는 Domain 동작을 구현하지 않고 Contract Interface, DTO와 테스트용 Stub Controller만 작성한다.
- Spring MVC Mapping과 Bean Validation은 Interface와 DTO에 선언한다.
- OpenAPI 설명이 필요한 경우 Swagger Annotation을 계약 코드에 선언한다.
- G3의 실제 Controller는 대응하는 Contract Interface를 구현한다.
- 생성된 OpenAPI Snapshot은 `docs/contracts/http/`에 커밋하고 직접 수정하지 않는다.
- CI는 코드에서 OpenAPI를 다시 생성해 커밋된 Snapshot과 의미상 같은지 검증한다.
- Domain Entity와 Persistence Entity를 HTTP DTO로 사용하지 않는다.

Spring Boot 4용 생성기 후보는 `springdoc-openapi 3.x`다. 최초 계획은 안정 버전 `3.0.3`을 검증하지만, 공식 호환성 표가 명시한 범위는 현재 Spring Boot 4.0.x이고 프로젝트 기준은 4.1.0이다. 따라서 3.0.3을 호환된다고 가정하지 않으며 Platform과 Admin Context Test 및 OpenAPI 생성 Test를 모두 통과한 경우에만 채택한다. 실패하면 G2를 중단하고 생성기 버전 또는 Spring Boot 버전 결정을 별도 ADR로 갱신한다.

## 결과

- Java 타입, Validation과 OpenAPI Schema의 중복이 줄어든다.
- 구현 전에 코드 형태의 HTTP 계약을 리뷰할 수 있다.
- 실제 Controller가 계약 Interface와 다른 Mapping 또는 타입을 갖기 어렵다.
- 생성 Snapshot을 통해 프론트엔드, 디자인과 외부 도구가 Java 코드를 읽지 않고도 계약을 사용할 수 있다.
- G2에서도 Spring Context와 문서 생성 테스트를 실행해야 하므로 Backend Foundation이 선행되어야 한다.
- springdoc가 표현하지 못하는 의미는 Annotation과 별도 정책 Markdown으로 보완한다.

## 대안

- YAML 우선: 구현 전 독립적인 계약에는 유리하지만 Java 타입과 Validation을 중복 관리한다.
- Controller 구현 우선: 설정은 단순하지만 G2 전에 동작 구현이 시작되어 문서 게이트가 무너진다.
- 별도 최상위 Contract 모듈: 여러 실행 앱이 계약을 공유하기 쉽지만 현재는 배포 경계별 소유권보다 추가 모듈 비용이 크다.

## 참고

- `springdoc-openapi 3.x` 공식 표는 Spring Boot 4.0.x 호환을 명시한다: <https://springdoc.org/v4/index.html#what-is-the-compatibility-matrix-of-springdoc-openapi-with-spring-boot>
- Spring Boot 4.1.0은 2026-06-10 정식 출시됐다: <https://spring.io/blog/2026/06/10/spring-boot-4/>
- Springdoc는 실행 중 Spring 설정, 클래스와 Annotation을 검사해 OpenAPI JSON/YAML을 생성한다: <https://github.com/springdoc/springdoc-openapi>
