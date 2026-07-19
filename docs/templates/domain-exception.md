# Domain Exception 명세 템플릿

## 도메인 실패

| Exception | 발생 조건 | 관련 규칙 ID | 복구 또는 대체 흐름 |
| --- | --- | --- | --- |

## Application 실패

| Exception | 발생 조건 | 재시도 | 외부 의존성 |
| --- | --- | --- | --- |

## G2 매핑

| Exception | 숫자 오류 코드 | HTTP 상태 | 외부 Message |
| --- | --- | --- | --- |

Domain Exception에는 HTTP 상태나 API 숫자 코드를 구현하지 않는다. G2 단계에서 HTTP Adapter 매핑을 정의한다.
