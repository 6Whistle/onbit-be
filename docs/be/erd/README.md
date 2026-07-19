# ERD 작성 기준

## 역할

ERD는 Domain Entity를 그대로 복사하지 않는다. Aggregate의 영속화 요구를 분석해 Persistence Entity와 데이터 제약을 표현한다.

```text
Domain Aggregate
→ 영속화 요구
→ Persistence Entity
→ ERD
→ Migration
```

## 컨텍스트별 문서

```text
docs/be/erd
├─ identity.md
├─ community.md
├─ broadcast.md
├─ streaming.md
└─ chat.md
```

각 문서는 다음을 포함한다.

- Mermaid ERD
- 테이블과 컬럼
- PK, FK, Unique 제약
- 인덱스
- 낙관적 잠금
- Aggregate와 테이블 매핑
- Enum, JSON, 시간 저장 방식
- 삭제와 보관 정책
- 개인정보와 암호화 대상

구현 이후 Migration이 실제 DB 변경의 기준이 되며, ERD는 같은 변경 단위에서 갱신한다.
