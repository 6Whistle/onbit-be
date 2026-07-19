# Identity Exception 카탈로그

## Domain 실패

| Exception | 발생 조건 | 관련 규칙 ID | 복구 또는 대체 흐름 |
| --- | --- | --- | --- |
| `AccountNotActive` | ACTIVE가 아닌 Account로 로그인 또는 Session 생성 | `BR-ID-010`, `BR-ID-015` | 정지 사유 안내 또는 새 가입 정책 적용 |
| `InvalidAccountStateTransition` | 허용되지 않은 Account 상태 전이 | `BR-ID-015`, `BR-ID-017` | 현재 상태를 다시 조회한다. |
| `AuthenticationFailed` | 비밀번호 등 자격 증명 불일치 | `BR-ID-010` | 동일한 일반 실패 응답 후 재시도한다. |
| `LoginIdentityAlreadyLinked` | 이미 연결된 Identity를 다시 연결 | `BR-ID-004` | 기존 연결을 사용한다. |
| `LoginIdentityConflict` | Identity 자연키가 다른 Account 또는 가입에 사용 중 | `BR-ID-004`, `BR-ID-005` | 기존 Account 인증 또는 다른 식별자를 사용한다. |
| `LoginIdentityNotFound` | 요청한 LoginIdentity가 Account에 없음 | `BR-ID-003` | 연결 상태를 다시 조회한다. |
| `LastLoginIdentityRemovalDenied` | ACTIVE Account의 마지막 Identity 해제 | `BR-ID-003` | 다른 로그인 수단을 먼저 연결한다. |
| `OAuthAccountLinkRequired` | 같은 이메일만 일치하고 OAuth Identity는 미연결 | `BR-ID-005` | 기존 Account로 인증한 뒤 명시적으로 연결한다. |
| `InvalidVerificationProof` | Challenge의 Proof가 일치하지 않음 | `BR-ID-006`, `BR-ID-007` | 남은 시도 횟수 내 다시 검증한다. |
| `VerificationChallengeExpired` | Challenge TTL 만료 | `BR-ID-007` | 새 Challenge를 발급한다. |
| `VerificationAttemptLimitExceeded` | 최대 검증 시도 횟수 초과 | `BR-ID-007` | 제한 정책에 따라 새 Challenge를 요청한다. |
| `VerificationDeliveryRateExceeded` | 대상·목적별 발급 또는 발송 제한 초과 | `BR-ID-009` | 제한 시간 후 재시도한다. |
| `RefreshTokenInvalid` | Token이 없거나 Session·Family와 불일치 | `BR-ID-011`, `BR-ID-012` | 다시 로그인한다. |
| `RefreshTokenReuseDetected` | 이미 폐기된 Refresh Token 제출 | `BR-ID-013` | Token Family 폐기 후 다시 로그인한다. |

## Application 실패

| Exception | 발생 조건 | 재시도 | 외부 의존성 |
| --- | --- | --- | --- |
| `VerificationDeliveryUnavailable` | 이메일·SMS 전달 Adapter 장애 | 지수 백오프 및 발송 멱등 키로 제한적 재시도 | SMTP Relay, 향후 SMS Provider |
| `OAuthProviderUnavailable` | Provider 검증 또는 Token 교환 장애 | 콜백 멱등성을 유지하며 제한적 재시도 | Google OAuth |
| `TemporaryIdentityStoreUnavailable` | Challenge 또는 Session 저장소 장애 | 동일 Command ID로 재시도 | Redis |
| `IdentityPersistenceUnavailable` | Account 저장 또는 조회 장애 | 트랜잭션 결과 확인 후 동일 멱등 키로 재시도 | RDB |
| `SecurityAuditUnavailable` | 감사 기록 전달 장애 | Outbox 또는 별도 재시도 정책 적용 | Audit Store |

## G2 매핑

숫자 오류 코드와 HTTP 상태는 아직 발급하지 않는다. G2에서 `20xxxx` 범위의 코드와 외부 Message를 등록하고 HTTP Adapter에서 매핑한다. Domain Exception에는 HTTP 상태나 숫자 오류 코드를 구현하지 않는다.
