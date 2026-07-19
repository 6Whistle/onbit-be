# Identity Context Overview

## 메타데이터

- 컨텍스트: `Identity`
- 상태: `APPROVED`

## 목적과 책임

- 해결하는 문제: 플랫폼 계정, 로그인 수단, 소유권 검증과 인증 세션의 생명주기를 일관되게 관리한다.
- 소유하는 개념: `Account`, `LoginIdentity`, `ContactPoint`, `PendingRegistration`, `VerificationChallenge`, `Session`, `RefreshTokenFamily`
- 소유하지 않는 개념: 커뮤니티 멤버십과 역할, 방송 권한, 방송별 Guest, 채팅 참여자, 이메일·SMS 전달 기술

## Ubiquitous Language

| 한국어 | 영문 | 정의 | 사용하지 않는 표현 |
| --- | --- | --- | --- |
| 계정 | Account | 플랫폼에서 한 사람의 인증 상태와 로그인 수단을 묶는 주체 | User Entity |
| 로그인 수단 | Login Identity | 계정에 연결된 비밀번호 또는 외부 Provider 식별자 | Account 자체 |
| 연락처 | Contact Point | 소유권 검증이 가능한 이메일 또는 전화번호 | Login Identity |
| 가입 대기 | Pending Registration | 이메일 검증 전 Redis에 보관되는 만료 가능한 가입 절차 | Pending Account |
| 검증 Challenge | Verification Challenge | 특정 목적과 방식으로 소유권 또는 인증 요소를 한 번 증명하는 만료 가능한 절차 | 2FA |
| 검증 목적 | Verification Purpose | 가입, 비밀번호 재설정, 연락처 변경, MFA 로그인 등 검증이 필요한 이유 | Method |
| 검증 방식 | Verification Method | Email Link, SMS OTP, TOTP처럼 증명을 수행하는 방식 | Purpose |
| 전달 채널 | Delivery Channel | Challenge를 사용자에게 전달하는 Email 또는 SMS 경로 | TOTP, MFA |
| 세션 | Session | 한 계정이 한 기기 또는 Client에서 유지하는 인증 단위 | Access Token |
| 토큰 패밀리 | Refresh Token Family | RTR 과정에서 이어지는 Refresh Token 계보 | Refresh Token 하나 |
| 다중 요소 인증 | MFA | 서로 다른 인증 요소를 둘 이상 요구하는 인증 정책 | 이메일·전화번호 검증 전체 |

## 모델 경계

```mermaid
flowchart LR
    PR["Pending Registration"] --> VC["Verification Challenge"]
    VC --> A["Account Aggregate"]
    A --> LI["Login Identity"]
    A --> CP["Contact Point"]
    A --> S["Session Aggregate"]
    S --> TF["Refresh Token Family"]
    MFA["MFA Policy (향후)"] -.-> VC
```

- `Account`는 계정 상태, 연락처와 로그인 수단 연결 규칙을 보호한다.
- `PendingRegistration`과 `VerificationChallenge`는 Redis에 TTL로 저장하는 독립적인 임시 모델이다.
- `Session`은 로그인 기기별 토큰 패밀리와 폐기 상태를 보호하는 별도 Aggregate다.
- `Verification`은 범용 모델이고, MFA는 서로 다른 인증 요소를 둘 이상 요구하는 별도 정책이다. TOTP와 Passkey처럼 외부 전달이 필요 없는 방식에는 Delivery Channel이 없다.
- Domain 모델은 Redis, RDB, JWT, SMTP 또는 OAuth SDK를 알지 않는다.

## Context 관계

- Upstream: 없음. Google OAuth Provider는 외부 시스템이다.
- Downstream: `Community`, `Broadcast`, `Chat`, `Admin`은 `AccountId`와 계정 상태 Projection을 사용한다.
- 입력 Command: `RequestRegistration`, `CompleteRegistration`, `AuthenticateWithPassword`, `AuthenticateWithOAuth`, `LinkLoginIdentity`, `RequestPasswordReset`, `ResetPassword`, `RotateRefreshToken`, `RevokeSession`, `SuspendAccount`, `ReactivateAccount`, `WithdrawAccount`
- 출력 Event: `AccountRegistered`, `LoginIdentityLinked`, `PasswordResetCompleted`, `AccountSuspended`, `AccountReactivated`, `AccountWithdrawn`, `VerificationCompleted`, `SessionCreated`, `RefreshTokenReuseDetected`, `SessionRevoked`

## 외부 의존성

- 필요한 Port: `AccountRepository`, `PendingRegistrationRepository`, `VerificationChallengeRepository`, `SessionRepository`, `PasswordHasher`, `TokenGenerator`, `OAuthIdentityProvider`, `VerificationDeliveryPort`, `SecurityAuditPort`, `Clock`
- 기술과 분리해야 하는 정책: 이메일 정규화, 명시적 계정 연결, Challenge 목적·방식·만료·시도 제한, RTR와 재사용 탐지, 전체 세션 폐기, 탈퇴 시 익명화

## 저장 원칙

- RDB에는 Account, LoginIdentity, 검증된 ContactPoint와 지속해야 하는 보안 감사 결과를 저장한다.
- Redis에는 PendingRegistration, VerificationChallenge, Session과 Refresh Token Family를 TTL과 함께 저장한다.
- Challenge의 증명 값과 Refresh Token은 원문 대신 해시를 저장한다.
- 발송에 필요한 연락처와 가입 payload는 저장 기간을 최소화하고 보호된 형태로 취급한다.
- 저장 기술 선택은 G2 Persistence 계약에서 확정하며 Domain 타입을 Persistence Entity와 동일시하지 않는다.
