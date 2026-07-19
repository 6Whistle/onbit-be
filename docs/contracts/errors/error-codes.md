# 오류 코드 레지스트리

## 등록 형식

| 숫자 코드 | 상수명 | 상태 | HTTP | 소유 컨텍스트 | 의미 | Domain/Application Exception |
| --- | --- | --- | --- | --- | --- | --- |
| `100101` | `REQUEST_VALIDATION_FAILED` | `ACTIVE` | `400` | Common | 요청 필드 검증 실패 | Request validation failure |

각 수직 기능의 G2 단계에서 정책에 따라 코드를 발급하고, 코드 순서를 재정렬하지 않는다.
