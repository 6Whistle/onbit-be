# Identity Domain Event 카탈로그

## 공통 정책

- Producer는 `Identity`다.
- 초기 Event Version은 `1`이다.
- Event Envelope는 `docs/contracts/events/event-envelope.md`를 따른다.
- Payload에는 이메일, 전화번호, 비밀번호 해시, 검증 Proof, OAuth Token, Refresh Token을 넣지 않는다.
- Ordering Key는 Account 관련 이벤트는 `accountId`, 검증 이벤트는 `challengeId`, 세션 이벤트는 `sessionId`다.
- Consumer는 이벤트 ID를 기준으로 멱등하게 처리한다.

## Event 목록

| Event Type | Aggregate | 발생 Command | 발생 조건 | 주요 Consumer | 관련 규칙 |
| --- | --- | --- | --- | --- | --- |
| `identity.account-registered` | Account | `RegisterAccount` | Account 최초 저장 완료 | Community Projection, Security Audit | `BR-ID-001`, `BR-ID-002` |
| `identity.login-identity-linked` | Account | `LinkLoginIdentity` | 새 로그인 수단 연결 완료 | Security Audit, Notification | `BR-ID-004`, `BR-ID-005` |
| `identity.login-identity-unlinked` | Account | `UnlinkLoginIdentity` | 로그인 수단 해제 완료 | Security Audit, Notification | `BR-ID-003` |
| `identity.password-reset-completed` | Account | `ResetPassword` | 비밀번호 교체 완료 | Session Revocation, Security Audit | `BR-ID-014` |
| `identity.account-suspended` | Account | `SuspendAccount` | SUSPENDED 전환 완료 | Session Revocation, Downstream Projection | `BR-ID-010`, `BR-ID-014` |
| `identity.account-reactivated` | Account | `ReactivateAccount` | SUSPENDED에서 ACTIVE 전환 완료 | Downstream Projection, Security Audit | `BR-ID-017` |
| `identity.account-withdrawn` | Account | `WithdrawAccount` | WITHDRAWN 전환 완료 | Session Revocation, Anonymization, Downstream Projection | `BR-ID-015`, `BR-ID-016` |
| `identity.verification-challenge-issued` | VerificationChallenge | `IssueChallenge` | Challenge 저장 완료 | Verification Delivery | `BR-ID-006`, `BR-ID-009` |
| `identity.verification-completed` | VerificationChallenge | `VerifyChallenge` | 올바른 Proof로 완료 | 목적별 Application Process | `BR-ID-006`, `BR-ID-007` |
| `identity.session-created` | Session | `CreateSession` | 기기별 Session 생성 완료 | Security Audit | `BR-ID-010`, `BR-ID-011` |
| `identity.refresh-token-rotated` | Session | `RotateRefreshToken` | 새 세대 Token 저장 완료 | Security Audit | `BR-ID-012` |
| `identity.refresh-token-reuse-detected` | Session | `DetectTokenReuse` | 폐기 Token 제출 감지 | Security Audit, Notification | `BR-ID-013` |
| `identity.session-revoked` | Session | `RevokeSession` | Session이 REVOKED로 전환 | Security Audit | `BR-ID-012`, `BR-ID-014` |
| `identity.all-sessions-revocation-requested` | Account | 상태 변경 Command | 모든 Session 폐기가 필요한 변경 완료 | Session Revocation Handler | `BR-ID-014` |

## Payload

| 이벤트 범주 | 필수 필드 | 선택 필드 | 개인정보 |
| --- | --- | --- | --- |
| Account | `accountId`, `occurredAt` | `identityType`, `provider`, `reasonCategory` | 없음 |
| Verification | `challengeId`, `purpose`, `channel`, `occurredAt` | 없음 | 없음 |
| Session | `sessionId`, `accountId`, `tokenFamilyId`, `occurredAt` | `revokeReason`, `tokenGeneration` | 없음 |

## 전달 정책

- Domain Event는 Aggregate의 상태 변경과 같은 작업 단위에서 수집한다.
- RDB Aggregate 이벤트의 외부 전달은 G2에서 Outbox 계약을 정의한다.
- Redis 임시 Aggregate 이벤트는 목적 작업과 감사 기록의 유실 허용 범위를 G2에서 정한다.
- `AllSessionsRevocationRequested` 처리는 중복되어도 모든 세션이 폐기된 같은 결과를 만들어야 한다.
- 재시도, Dead Letter와 보존 기간은 AsyncAPI 및 운영 정책에서 확정한다.

## 호환성

- 선택 필드는 하위 호환 방식으로 추가할 수 있다.
- Event Type, Version, 식별자와 발생 시각의 의미는 같은 버전에서 변경하거나 삭제하지 않는다.
- 민감정보를 추가하지 않으며 필요하면 별도 권한이 적용된 감사 모델을 사용한다.
