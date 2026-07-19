# Aggregate 명세 템플릿

## 구성

- Aggregate Root:
- 내부 Entity:
- Value Object:
- Repository Port:

## Command와 규칙

| Command | 선행 조건 | 상태 변경 | 발행 Event | Exception |
| --- | --- | --- | --- | --- |

## 불변식

| 규칙 ID | 규칙 | 보호 방식 | 테스트 |
| --- | --- | --- | --- |

## 상태 전이

```mermaid
stateDiagram-v2
    [*] --> INITIAL
```

## 경계

- 트랜잭션 경계:
- 동시성 정책:
- Aggregate 밖에서 조회할 Projection:
