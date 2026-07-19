# 용어집

이 문서는 스트리밍 프로토콜과 인프라 기술 용어를 설명한다. 제품과 도메인에서 사용하는 Ubiquitous Language의 기준은 `docs/context/ubiquitous-language.md`다.

## 라이브 세션 (Live Session)

스트리머가 시작한 한 번의 현재 또는 과거 방송 세션이다.

## 스트림 키 (Stream Key)

송출 인입 요청을 식별하고 허가하기 위한 비공개 키 또는 토큰이다.

## 인입 (Ingest)

방송 도구나 송출자로부터 영상 스트림을 수신하는 과정이다.

## 세그먼트 (Segment)

스트리밍 재생에 사용하는 작은 미디어 파일 조각이다. 특히 HLS 방식에서 사용한다.

## 플레이리스트 (Playlist)

재생 가능한 세그먼트와 재생 순서를 기술하는 매니페스트 파일이다.

## HLS

HTTP Live Streaming의 약어다. 플레이리스트와 미디어 세그먼트를 HTTP로 전달하는 스트리밍 프로토콜이다.

## 실시간 채팅 (Realtime Chat)

라이브 세션에 연결된 채팅방 기반 기능이다. WebSocket을 사용하며 필요에 따라 Redis나 영속 저장소를 이용한다.

## AWS 에뮬레이터

S3, SQS 같은 AWS 서비스를 로컬에서 모사하는 개발 환경이다. LocalStack 또는 동등한 도구를 후보로 둔다.
