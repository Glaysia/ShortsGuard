# Shorts Guard

독립 구현. YouTube 쇼츠를 감지하면 Android 접근성 서비스로 뒤로 이동한다. 일반 영상과 인스타그램은 차단 대상이 아니다. 페이지 로드 자체를 차단하지 않는다.

YouTube 앱은 쇼츠 플레이어 UI를, 브라우저는 주소창의 youtube.com/shorts 경로와 플레이어 UI를 검사한다. Chrome WebAPK 등 주소창 없는 PWA는 실제로 노출되는 접근성 노드에 따라 감지 여부가 달라진다. 앱 업데이트, 언어, 브라우저 종류에 따라 규칙을 추가할 수 있다. 접근성 이벤트와 노드는 저장하거나 전송하지 않으며 INTERNET 권한을 요청하지 않는다.

빌드에는 Android API 35, SDK Build Tools 35.0.1, JDK 및 zip이 필요하다. ANDROID_JAR, BUILD_TOOLS, JAVA_HOME을 지정하고 `bash build.sh`를 실행한다. APK는 `dist/ShortsGuard.apk`에 생성된다. 로컬 디버그 서명이며 키는 저장소 밖에 보관한다.

설치 후 Android 접근성 설정에서 Shorts Guard를 켠다. OS가 사이드로드 앱의 접근성 권한을 제한하면 앱 정보 화면에서 사용자 본인이 제한된 설정을 허용해야 할 수 있다. 같은 화면을 두 차단기가 처리하지 않도록 검증할 때 NoShorts는 잠시 끈다.

License: AGPL-3.0-or-later. See LICENSE.

harryp 실기기 점검: NoShorts를 잠시 제외하고 YouTube 앱의 Shorts 탭과 Chrome의 `m.youtube.com/shorts`에서 Shorts Guard 자체의 감지 및 Android 뒤로 가기 요청 성공을 확인했다. Chrome의 일반 `/watch` 영상은 계속 열려 있었다. YouTube PWA는 설치되어 있지 않아 검증하지 못했다. 디버그 로그에는 감지한 화면 종류(앱/웹)와 동작 요청 결과만 남으며 화면 내용이나 URL은 기록하지 않는다.
