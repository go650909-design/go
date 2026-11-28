# Gemini Glass Bridge Beta 3

첨부 CyanBridge 원본 기반 개인 테스트용 수정본. 기존 라이선스와 SDK 조건 유지.

## 빌드
Android Studio에서 android/CyanBridge 열기. 원본 Gradle wrapper 9.6.1, compile SDK 37.1, NDK 27.2.12479018 및 원본 의존성 필요. `./gradlew :app:assembleDebug` (Windows: gradlew.bat). 원본과 동일 applicationId이므로 서명 충돌 가능. 기존 앱 삭제 전 데이터 백업.

## 테스트
1. 공식 Gemini 앱 설치, Google 계정 로그인, 기본 디지털 어시스턴트를 Gemini로 설정.
2. 안경 페어링 후 CyanBridge 화면에서 기기 연결.
3. 잠금 해제 상태에서 음성 테스트 버튼 및 안경 AI 버튼 테스트.
4. 이미지 테스트로 촬영/전송 후 Gemini에서 첨부와 질문을 확인하고 직접 전송.
5. 응답 오디오가 안경으로 출력되는지 확인.

## 변경 및 제한
안경 질문 라우팅을 PHONE_ASSISTANT로 고정. 이미지 공유는 Gemini/Google 앱에 명시적 ACTION_SEND, FileProvider URI 읽기 권한을 사용. Tasker 및 AutoInput 필수 조건 제거(이 경로만). 음성은 Google 기본 어시스턴트 호출, 실패하면 Gemini 앱 실행 시도. Google 앱이 실제 Gemini 모드인지 사용자가 확인해야 함. 자동 제출, 답변 추출, 잠금화면/백그라운드 실행, 카메라 호환성 보장 없음. 기존 로컬 AI/Pro/Live 코드 및 다른 기능의 네트워크 동작은 제거하지 않았음. 별도 API 키는 수정된 안경 질문 경로에 필요하지 않음. 빌드 및 실기기 미검증. 원본 SDK 재배포 조건 별도 확인.
