# 백엔드 API 초안

## 목적

예상 API 표면을 기록한다. 확정된 OpenAPI 계약은 아니다.

## Platform API 후보

- 라이브 방송 생성 및 시작 요청
- 라이브 방송 종료 요청
- 라이브 방송 상태 조회
- 재생 메타데이터 조회
- 채팅방 참여
- WebSocket 채팅 메시지 전송
- 최근 채팅 메시지 조회

## Streaming API 또는 이벤트 후보

`boot/platform`과 `boot/streaming` 사이에 사용할 내부 계약이다.

- 송출 연결 시 스트림 키 검증
- 스트리밍 작업 상태 조회
- 스트리밍 작업 종료 요청
- HLS 재생 준비 완료 통지
- 스트리밍 작업 실패 통지
- 방송 종료 통지

HTTP, 메시지 큐 또는 두 방식을 조합할지는 세부 설계에서 결정한다.

## Admin API 후보

- 진행 중인 라이브 방송 목록 조회
- 라이브 방송 강제 종료
- 스트림 상태 확인
- 채팅 메시지 확인
- 채팅 메시지 또는 사용자 제재

## Batch 및 내부 작업 후보

초기 배치 작업은 HTTP API 없이 예약 작업이나 큐 소비자로 실행할 수 있다.

- 만료된 스트리밍 결과물 정리
- 종료된 세션 마감
- 방송 종료 후 메타데이터 저장
- 향후 다시보기를 지원할 경우 VOD 결과물 준비

## WebSocket 이벤트 후보

채팅 이벤트:

- `chat.join`
- `chat.message`
- `chat.leave`
- `chat.moderated`

스트림 이벤트:

- `stream.started`
- `stream.ready`
- `stream.ended`
- `stream.failed`
- `stream.status_changed`
