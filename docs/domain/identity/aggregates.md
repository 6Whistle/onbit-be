# Identity Aggregate 명세

## 비즈니스 규칙

| 규칙 ID | 규칙 | 보호 방식 | 검증 테스트 |
| --- | --- | --- | --- |
| `BR-ID-001` | 이메일 기반 Account는 이메일 소유권 검증이 끝난 후에만 생성한다. | 가입 Application Service가 완료된 Challenge를 요구 | 미검증 가입 거부 |
| `BR-ID-002` | Account 생성은 Registration ID에 대해 멱등해야 한다. | Registration ID 멱등 키와 DB 유니크 제약 | 가입 완료 중복 요청 |
| `BR-ID-003` | ACTIVE Account에는 로그인 가능한 LoginIdentity가 최소 하나 있어야 한다. | Account가 해제 전 개수를 검사 | 마지막 Identity 해제 거부 |
| `BR-ID-004` | OAuth LoginIdentity는 `provider + providerSubject` 조합으로 식별한다. | Domain Value Object와 DB 유니크 제약 | 같은 Provider Subject 중복 연결 |
| `BR-ID-005` | 이메일 일치만으로 LoginIdentity를 기존 Account에 자동 연결하지 않는다. | 계정 연결 Use Case가 최근 소유권 증명을 요구 | 동일 이메일 OAuth 충돌 |
| `BR-ID-006` | VerificationChallenge는 Purpose와 Method를 가지며 한 번만 완료할 수 있다. | Challenge 상태 전이와 Redis 원자 연산 | 완료 Challenge 재사용 |
| `BR-ID-007` | 만료되거나 최대 시도 횟수를 넘긴 Challenge는 검증할 수 없다. | Clock과 AttemptCount 검사 | 만료·시도 초과 검증 |
| `BR-ID-008` | 가입 완료 전 정보는 Account가 아닌 만료 가능한 PendingRegistration이다. | 별도 Repository와 TTL | 만료 시 Account 미생성 |
| `BR-ID-009` | Challenge 발급과 전달은 대상·목적별 속도 제한을 적용한다. | Rate Limit Port | 반복 발송 제한 |
| `BR-ID-010` | ACTIVE Account만 새 Session을 만들 수 있다. | 인증 Use Case의 Account 상태 검사 | 정지·탈퇴 Account 로그인 |
| `BR-ID-011` | Session은 기기별로 독립된 Refresh Token Family를 가진다. | Session 생성 시 새 Family ID 발급 | 다중 기기 독립 폐기 |
| `BR-ID-012` | Refresh Token은 사용할 때마다 회전하며 이전 토큰은 폐기한다. | Token 세대 비교와 Redis 원자 연산 | 회전 전 Token 재사용 |
| `BR-ID-013` | 폐기된 Refresh Token 재사용 시 해당 Token Family 전체를 폐기한다. | 소비 Token 기록과 Family 상태 전이 | 탈취 Token 재사용 탐지 |
| `BR-ID-014` | 비밀번호 재설정, 정지, 탈퇴 시 Account의 모든 Session을 폐기한다. | 폐기 요청 이벤트와 멱등 Consumer | 계정 단위 전체 폐기 |
| `BR-ID-015` | WITHDRAWN Account는 다시 활성화하거나 인증에 사용할 수 없다. | Account 상태 전이 | 탈퇴 Account 재활성화 |
| `BR-ID-016` | 탈퇴 시 AccountId 참조는 유지하고 자격 증명을 제거하며 개인정보를 익명화한다. | 탈퇴 Process와 익명화 Port | 탈퇴 후 참조·PII 검증 |
| `BR-ID-017` | 정지 해제는 SUSPENDED Account만 ACTIVE로 전환할 수 있다. | Account 상태 전이 | 정지 해제 허용 상태 |

## Account Aggregate

- Aggregate Root: `Account`
- 내부 Entity: `LoginIdentity`, `ContactPoint`
- Value Object: `AccountId`, `AccountStatus`, `LoginIdentityId`, `IdentityType`, `OAuthProvider`, `ProviderSubject`, `NormalizedEmail`, `PasswordHash`
- Repository Port: `AccountRepository`

| Command | 선행 조건 | 상태 변경 | 발행 Event | Exception |
| --- | --- | --- | --- | --- |
| `RegisterAccount` | 검증 완료, 중복 없음 | ACTIVE Account와 최초 Identity 생성 | `AccountRegistered` | `LoginIdentityConflict` |
| `LinkLoginIdentity` | Account ACTIVE, 소유권 확인 | Identity 추가 | `LoginIdentityLinked` | `LoginIdentityAlreadyLinked` |
| `UnlinkLoginIdentity` | 다른 Identity가 남음 | Identity 제거 | `LoginIdentityUnlinked` | `LastLoginIdentityRemovalDenied` |
| `ResetPassword` | 재설정 검증 완료 | PasswordHash 교체 | `PasswordResetCompleted` | `LoginIdentityNotFound` |
| `SuspendAccount` | ACTIVE | SUSPENDED 전환 | `AccountSuspended` | `InvalidAccountStateTransition` |
| `ReactivateAccount` | SUSPENDED | ACTIVE 전환 | `AccountReactivated` | `InvalidAccountStateTransition` |
| `WithdrawAccount` | ACTIVE 또는 SUSPENDED | WITHDRAWN 전환, 인증 정보 제거 | `AccountWithdrawn` | `InvalidAccountStateTransition` |

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: 검증 후 가입
    ACTIVE --> SUSPENDED: 운영 정지
    SUSPENDED --> ACTIVE: 정지 해제
    ACTIVE --> WITHDRAWN: 탈퇴
    SUSPENDED --> WITHDRAWN: 탈퇴
    WITHDRAWN --> [*]
```

- 트랜잭션 경계: Account 상태와 내부 LoginIdentity·ContactPoint 변경을 하나의 트랜잭션으로 저장한다.
- 동시성 정책: Account 버전을 이용한 낙관적 잠금과 LoginIdentity 자연키 유니크 제약을 함께 사용한다.
- Projection: Account 상태, 표시용 익명화 식별 정보. 자격 증명과 Provider Token은 노출하지 않는다.

## VerificationChallenge Aggregate

- Aggregate Root: `VerificationChallenge`
- 내부 Entity: 없음
- Value Object: `ChallengeId`, `VerificationPurpose`, `VerificationMethod`, `DeliveryChannel`, `TargetFingerprint`, `ProofHash`, `AttemptCount`, `Expiration`
- Repository Port: `VerificationChallengeRepository`

| Command | 선행 조건 | 상태 변경 | 발행 Event | Exception |
| --- | --- | --- | --- | --- |
| `IssueChallenge` | 속도 제한 이내 | ISSUED 생성 | `VerificationChallengeIssued` | `VerificationDeliveryRateExceeded` |
| `VerifyChallenge` | ISSUED, 미만료, 시도 가능 | COMPLETED 또는 시도 증가 | `VerificationCompleted` | `InvalidVerificationProof` |
| `ExpireChallenge` | 만료 시각 도달 | EXPIRED 전환 | 없음 | 없음 |

```mermaid
stateDiagram-v2
    [*] --> ISSUED
    ISSUED --> COMPLETED: 올바른 증명
    ISSUED --> LOCKED: 최대 시도 초과
    ISSUED --> EXPIRED: TTL 만료
    COMPLETED --> CONSUMED: 목적 작업 완료
    COMPLETED --> EXPIRED: 완료 유예 만료
```

- 트랜잭션 경계: 검증 시도 횟수, 상태 변경과 1회 완료를 Redis 원자 연산으로 보호한다.
- 동시성 정책: 동일 Challenge의 성공은 한 번만 허용한다. 목적 작업은 별도 멱등 키로 재시도할 수 있다.
- Projection: 외부에는 만료 시각과 재시도 가능 여부만 제공하며 대상과 Proof를 노출하지 않는다.

## PendingRegistration Aggregate

- Aggregate Root: `PendingRegistration`
- 내부 Entity: 없음
- Value Object: `RegistrationId`, `NormalizedEmail`, `PasswordHash`, `ChallengeId`, `Expiration`
- Repository Port: `PendingRegistrationRepository`
- 불변식: 가입 Challenge와 같은 생명주기를 가지며 Account 생성 완료 후 소비된다.
- 트랜잭션 경계: Redis에 TTL로 저장한다. Challenge 완료와 RDB Account 생성은 Application Service가 Registration ID 멱등성으로 조정한다.

## Session Aggregate

- Aggregate Root: `Session`
- 내부 Entity: `RefreshTokenRecord`
- Value Object: `SessionId`, `AccountId`, `ClientId`, `TokenFamilyId`, `TokenHash`, `TokenGeneration`, `Expiration`
- Repository Port: `SessionRepository`

| Command | 선행 조건 | 상태 변경 | 발행 Event | Exception |
| --- | --- | --- | --- | --- |
| `CreateSession` | Account ACTIVE | ACTIVE Session 생성 | `SessionCreated` | `AccountNotActive` |
| `RotateRefreshToken` | 현재 세대 Token 유효 | 이전 Token 폐기, 세대 증가 | `RefreshTokenRotated` | `RefreshTokenInvalid` |
| `DetectTokenReuse` | 폐기 Token 제출 | Family와 Session 폐기 | `RefreshTokenReuseDetected`, `SessionRevoked` | `RefreshTokenReuseDetected` |
| `RevokeSession` | 제한 없음 | REVOKED 전환 | `SessionRevoked` | 없음 |

```mermaid
stateDiagram-v2
    [*] --> ACTIVE
    ACTIVE --> ACTIVE: Refresh Token 회전
    ACTIVE --> REVOKED: 로그아웃 또는 보안 조치
    ACTIVE --> EXPIRED: 만료
    REVOKED --> [*]
    EXPIRED --> [*]
```

- 트랜잭션 경계: 한 Token Family의 검증, 이전 Token 폐기와 새 Token 저장을 Redis 원자 연산으로 수행한다.
- 동시성 정책: 같은 Refresh Token의 동시 요청 중 하나만 성공하며 나머지는 재사용 탐지 정책을 따른다.
- Projection: 사용자가 확인할 세션 생성 시각, 최근 사용 시각, Client 표시 정보. TokenHash는 노출하지 않는다.
