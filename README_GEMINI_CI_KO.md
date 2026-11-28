# Gemini Glass Bridge 3.1 — 자동 APK 빌드

3.0의 앱 기능은 그대로 유지하고 GitHub-hosted Actions 빌드만 추가했습니다.

1. GitHub에서 새 비공개 저장소를 생성합니다.
2. ZIP을 풀고 내부 파일 전체(숨김 폴더 .github 포함)를 Git으로 올립니다. 웹 업로드는 파일 수 제한이 있으므로 GitHub Desktop 또는 git push 권장. 기존 원본 CI 워크플로는 비활성화 폴더로 이동했습니다.
3. Actions → Gemini Glass Bridge APK → Run workflow (또는 main/master push 시 자동 실행).
4. 성공한 실행의 Artifacts → GeminiGlassBridge-3.1-APK를 내려받고 압축 해제 후 APK 설치.

주의: ARM64 전용, Android 9 이상(원본 minSdk 28). 원본 CyanBridge와 동일 패키지명이라 서명이 다르면 함께 설치하거나 덮어쓸 수 없습니다. 기존 앱 삭제 전 데이터 백업 필요. 매번 생성되는 디버그 키는 동일하지 않을 수 있습니다.

원본 ZIP에는 Myvu 서브모듈이 비어 있어 빌드 시 공개 저장소에서 복원합니다. 원본 정확한 커밋은 ZIP에 없으므로 기본 HEAD는 재현성이 보장되지 않습니다. 수동 실행 시 검증된 40자리 커밋 SHA를 지정할 수 있습니다. Meta SDK 토큰은 사용하지 않습니다. 원본 코드가 Meta SDK 없이 컴파일되는지는 미검증입니다. SDK 37.1 및 원본 의존성의 원격 제공 여부도 실제 CI에서 확인해야 합니다.

실패 시 Actions 단계 로그 및 build-diagnostics를 확인하세요. 이 패키지는 실제 GitHub 실행 또는 APK 컴파일을 완료한 것이 아닙니다. 원본 라이선스 및 SDK 재배포 조건을 확인하고 공개 배포하지 마세요.
