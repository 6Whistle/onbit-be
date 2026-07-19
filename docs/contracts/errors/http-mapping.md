# Exception과 HTTP 오류 매핑

## 예외 분류

- Domain Exception: 비즈니스 규칙 위반
- Application Exception: 유스케이스 조율 실패
- Infrastructure Exception: DB, Redis, AWS, FFmpeg 등 기술 실패

Infrastructure Exception과 스택 트레이스는 외부 응답에 직접 노출하지 않는다.

## 매핑 형식

| Exception | 숫자 코드 | HTTP 상태 | 재시도 | 외부 Message 정책 |
| --- | --- | --- | --- | --- |

각 컨텍스트의 G2 단계에서 행을 추가한다. Domain Exception은 HTTP를 알지 않으며 `boot`의 HTTP Adapter가 이 표를 기준으로 변환한다.

## Validation 응답

```json
{
  "code": 100101,
  "message": "요청 값이 올바르지 않습니다.",
  "errors": [
    {
      "field": "scheduledAt",
      "reason": "현재 시각 이후여야 합니다."
    }
  ]
}
```
