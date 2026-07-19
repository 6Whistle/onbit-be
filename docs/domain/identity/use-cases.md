# Identity Use Cases

## UC-ID-001 이메일 가입 요청

- 주체: 미인증 사용자
- 선행 조건: 사용할 수 있는 이메일과 정책을 만족하는 비밀번호가 있다.
- 입력 Command: `RequestRegistration`
- 정상 흐름: 이메일을 정규화하고 중복 여부를 확인한 뒤 PendingRegistration과 가입 목적의 VerificationChallenge를 생성하고 인증 메일을 발송한다.
- 대체 흐름: 아직 유효한 가입 절차가 있으면 발송 제한을 확인한 뒤 Challenge를 교체하거나 재발송한다.
- 실패 흐름: 이미 사용 중인 이메일, 비밀번호 정책 위반, 발송 제한 초과를 거부한다.
- 완료 조건: 만료 시간이 있는 가입 절차와 Challenge가 생성된다.
- 발행 Event: `VerificationChallengeIssued`
- Domain Exception: `LoginIdentityConflict`, `VerificationDeliveryRateExceeded`
- 관련 규칙: `BR-ID-001`, `BR-ID-006`, `BR-ID-007`, `BR-ID-009`

## UC-ID-002 이메일 가입 완료

- 주체: 미인증 사용자
- 선행 조건: PendingRegistration과 연결된 유효한 Challenge가 있다.
- 입력 Command: `CompleteRegistration`
- 정상 흐름: Challenge를 검증 완료로 표시하고 Account, 검증된 Email ContactPoint, Password LoginIdentity를 한 번만 생성한다.
- 대체 흐름: DB 저장 실패 후 동일 Registration ID로 재시도하면 기존 결과를 반환하거나 생성을 재개한다.
- 실패 흐름: 잘못된 증명, 만료, 시도 초과, 최종 이메일 충돌을 거부한다.
- 완료 조건: ACTIVE Account가 생성되고 임시 가입 데이터가 소비된다.
- 발행 Event: `VerificationCompleted`, `AccountRegistered`
- Domain Exception: `InvalidVerificationProof`, `VerificationChallengeExpired`, `VerificationAttemptLimitExceeded`, `LoginIdentityConflict`
- 관련 규칙: `BR-ID-001`, `BR-ID-002`, `BR-ID-006`, `BR-ID-007`, `BR-ID-008`

## UC-ID-003 비밀번호 로그인

- 주체: 등록된 사용자
- 선행 조건: Password LoginIdentity가 연결되어 있다.
- 입력 Command: `AuthenticateWithPassword`
- 정상 흐름: 자격 증명과 Account 상태를 검증하고 기기별 Session과 토큰 패밀리를 생성한다.
- 실패 흐름: 자격 증명 불일치 또는 비활성 Account는 인증하지 않는다.
- 완료 조건: Access Token과 Refresh Token이 발급된다.
- 발행 Event: `SessionCreated`
- Domain Exception: `AuthenticationFailed`, `AccountNotActive`
- 관련 규칙: `BR-ID-003`, `BR-ID-010`, `BR-ID-011`

## UC-ID-004 Google OAuth 가입·로그인·연결

- 주체: Google 인증 사용자 또는 인증된 Account
- 선행 조건: Google Provider가 반환한 식별자를 검증할 수 있다.
- 입력 Command: `AuthenticateWithOAuth`, `LinkLoginIdentity`
- 정상 흐름: 연결된 `provider + providerSubject`가 있으면 로그인하고, 없으면 새 Account를 만들거나 인증된 기존 Account에 명시적으로 연결한다.
- 실패 흐름: 같은 이메일의 기존 Account만 발견되면 자동 연결하지 않고 기존 계정 인증을 요구한다.
- 완료 조건: Google LoginIdentity가 정확히 하나의 Account에 연결된다.
- 발행 Event: `AccountRegistered`, `LoginIdentityLinked`, `SessionCreated`
- Domain Exception: `OAuthAccountLinkRequired`, `LoginIdentityAlreadyLinked`, `LoginIdentityConflict`
- 관련 규칙: `BR-ID-004`, `BR-ID-005`, `BR-ID-010`

## UC-ID-005 로그인 수단 해제

- 주체: 인증된 사용자
- 선행 조건: Account 소유권을 최근에 확인했고 대상 LoginIdentity가 연결되어 있다.
- 입력 Command: `UnlinkLoginIdentity`
- 정상 흐름: 다른 로그인 수단이 남아 있으면 대상 연결을 해제한다.
- 실패 흐름: 마지막 로그인 수단이거나 다른 Account에 관한 요청이면 거부한다.
- 완료 조건: 대상 LoginIdentity가 더 이상 인증에 사용되지 않는다.
- 발행 Event: `LoginIdentityUnlinked`
- Domain Exception: `LastLoginIdentityRemovalDenied`, `LoginIdentityNotFound`
- 관련 규칙: `BR-ID-003`, `BR-ID-005`

## UC-ID-006 비밀번호 재설정

- 주체: 비밀번호를 잊은 사용자
- 선행 조건: Password LoginIdentity에 연결된 검증 가능한 이메일이 있다.
- 입력 Command: `RequestPasswordReset`, `ResetPassword`
- 정상 흐름: 재설정 목적의 Challenge를 검증하고 비밀번호를 변경한 뒤 모든 Session을 폐기한다.
- 실패 흐름: Account 존재 여부는 외부 응답으로 노출하지 않으며 잘못되거나 만료된 Challenge를 거부한다.
- 완료 조건: 새 비밀번호만 유효하고 기존 세션은 사용할 수 없다.
- 발행 Event: `VerificationCompleted`, `PasswordResetCompleted`, `AllSessionsRevocationRequested`
- Domain Exception: `InvalidVerificationProof`, `VerificationChallengeExpired`, `VerificationAttemptLimitExceeded`
- 관련 규칙: `BR-ID-006`, `BR-ID-007`, `BR-ID-012`, `BR-ID-014`

## UC-ID-007 토큰 갱신과 재사용 탐지

- 주체: 로그인된 Client
- 선행 조건: Refresh Token과 활성 Session이 있다.
- 입력 Command: `RotateRefreshToken`
- 정상 흐름: 토큰 해시와 세대를 확인하고 새 토큰 쌍을 발급한 뒤 이전 토큰을 폐기한다.
- 실패 흐름: 폐기된 토큰 재사용이면 패밀리 전체를 폐기하고 보안 감사를 남긴다.
- 완료 조건: 가장 최근 Refresh Token만 다음 회전에 사용할 수 있다.
- 발행 Event: `RefreshTokenRotated`, `RefreshTokenReuseDetected`, `SessionRevoked`
- Domain Exception: `RefreshTokenInvalid`, `RefreshTokenReuseDetected`
- 관련 규칙: `BR-ID-011`, `BR-ID-012`, `BR-ID-013`

## UC-ID-008 세션 로그아웃

- 주체: 인증된 사용자
- 선행 조건: 하나 이상의 Session이 있다.
- 입력 Command: `RevokeSession`, `RevokeAllSessions`
- 정상 흐름: 현재 Session 또는 Account의 모든 Session을 폐기한다.
- 완료 조건: 대상 Refresh Token Family를 더 이상 사용할 수 없다.
- 발행 Event: `SessionRevoked`
- Domain Exception: 없음. 이미 폐기된 Session 요청은 멱등하게 성공한다.
- 관련 규칙: `BR-ID-010`, `BR-ID-012`

## UC-ID-009 계정 정지와 해제

- 주체: 운영 권한을 가진 관리자
- 선행 조건: 정지 대상은 ACTIVE, 해제 대상은 SUSPENDED 상태다.
- 입력 Command: `SuspendAccount`, `ReactivateAccount`
- 정상 흐름: 정지 시 SUSPENDED로 전환하고 모든 Session 폐기를 요청한다. 해제 시 기존 세션을 복원하지 않고 ACTIVE로 전환한다.
- 완료 조건: 정지 중 새 로그인과 토큰 갱신이 차단되고, 해제 후에는 새 인증으로 로그인할 수 있다.
- 발행 Event: `AccountSuspended`, `AccountReactivated`, `AllSessionsRevocationRequested`
- Domain Exception: `InvalidAccountStateTransition`
- 관련 규칙: `BR-ID-010`, `BR-ID-014`, `BR-ID-017`

## UC-ID-010 회원 탈퇴

- 주체: 최근 소유권을 확인한 사용자
- 선행 조건: Account가 ACTIVE 또는 SUSPENDED 상태다.
- 입력 Command: `WithdrawAccount`
- 정상 흐름: WITHDRAWN으로 전환하고 LoginIdentity와 인증 정보를 제거하며 세션 폐기 및 개인정보 익명화를 요청한다.
- 완료 조건: AccountId의 참조 무결성은 유지되지만 계정은 로그인과 복구에 사용할 수 없다.
- 발행 Event: `AccountWithdrawn`, `AllSessionsRevocationRequested`
- Domain Exception: `InvalidAccountStateTransition`
- 관련 규칙: `BR-ID-015`, `BR-ID-016`
