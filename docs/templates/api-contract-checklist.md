# API Contract 체크리스트

## HTTP

- [ ] Path와 HTTP Method가 Use Case의 의미와 일치한다.
- [ ] Request와 Response Schema에 필수 여부와 예시가 있다.
- [ ] 인증 주체와 권한이 명시되어 있다.
- [ ] 숫자 오류 코드와 HTTP 상태가 레지스트리에 연결되어 있다.
- [ ] Pagination과 정렬 방식이 명시되어 있다.
- [ ] 중복 요청 가능성이 있으면 Idempotency 정책이 있다.
- [ ] 호환되지 않는 변경의 버전과 폐기 일정이 있다.
- [ ] API Contract Interface와 전용 DTO에서 OpenAPI Snapshot을 다시 생성할 수 있다.
- [ ] 생성된 Snapshot을 직접 수정하지 않았고 코드와 의미상 일치한다.

## Event

- [ ] Event Type, Version, Producer, Consumer가 명시되어 있다.
- [ ] Payload가 Domain Entity나 Persistence Entity를 직접 노출하지 않는다.
- [ ] Ordering Key와 Idempotency Key가 정의되어 있다.
- [ ] 재시도와 Dead Letter 정책이 있다.
- [ ] 개인정보 포함 여부와 보존 기간이 정의되어 있다.

## 검증

- [ ] 코드에서 생성된 OpenAPI와 AsyncAPI가 구문 검증을 통과한다.
- [ ] Contract Test가 성공·오류 예시를 검증한다.
- [ ] 디자인 화면 상태가 오류 코드와 연결되어 있다.
