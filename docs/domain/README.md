# 도메인 명세 안내

## 디렉터리 구조

각 바운디드 컨텍스트는 다음 문서를 소유한다.

```text
docs/domain/<context>
├─ overview.md
├─ use-cases.md
├─ aggregates.md
├─ domain-events.md
└─ exceptions.md
```

## Ubiquitous Language

- 여러 컨텍스트와 제품·디자인이 공유하는 용어는 `docs/context/ubiquitous-language.md`에서 관리한다.
- 컨텍스트 내부에서만 사용하는 용어는 해당 `overview.md`에서 관리한다.
- 같은 단어가 컨텍스트마다 다른 의미를 가지면 억지로 합치지 않고 각 컨텍스트의 의미를 명시한다.
- 승인된 영문 용어를 코드의 클래스, 메서드, Command, Event 이름에 사용한다.

## 작성 순서

1. `docs/templates/feature-brief.md`
2. `docs/templates/domain-overview.md`
3. `docs/templates/use-case.md`
4. `docs/templates/aggregate.md`
5. `docs/templates/domain-event.md`
6. `docs/templates/domain-exception.md`

G1 승인 전에는 대응하는 도메인 코드를 구현하지 않는다.
