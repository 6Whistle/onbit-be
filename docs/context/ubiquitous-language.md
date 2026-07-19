# Ubiquitous Language

## 목적

기획, 도메인, API, 디자인, 코드에서 같은 개념을 같은 이름으로 사용한다. 이 문서는 여러 바운디드 컨텍스트에서 함께 사용하는 용어만 관리한다.

## 용어 등록 규칙

| 한국어 | 영문 | 정의 | 소유 컨텍스트 | 사용하지 않는 표현 |
| --- | --- | --- | --- | --- |
| 방송 | Broadcast | 커뮤니티에서 생성하는 제품 관점의 라이브 방송 | Broadcast | LiveStream |
| 송출 세션 | Stream Session | 실제 영상 인입과 처리 상태를 관리하는 기술적 세션 | Streaming | Broadcast |
| 커뮤니티 | Community | 멤버십과 방송 권한을 공유하는 지속형 그룹 | Community | Channel |
| 게스트 | Guest | 계정이나 멤버십 없이 특정 방송에 초대된 임시 참여자 | Broadcast | Anonymous User |
| 계정 | Account | 플랫폼 로그인 수단과 인증 상태를 묶는 지속적인 주체 | Identity | User Entity |
| 로그인 수단 | Login Identity | 계정에 연결된 비밀번호 또는 외부 Provider 식별자 | Identity | Account |
| 검증 | Verification | 특정 목적을 위해 이메일·전화번호 등의 소유권이나 인증 요소를 증명하는 절차 | Identity | 2FA |
| 세션 | Session | 한 계정이 한 기기 또는 Client에서 유지하는 인증 단위 | Identity | Access Token |

새 용어는 정의, 소유 컨텍스트, 금지 또는 대체 표현을 함께 기록한다.
