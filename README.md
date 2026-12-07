<p align="center">
  <img src="res/mipmap-xxxhdpi/ic_launcher.png" alt="Shorts Guard 앱 아이콘" width="112">
</p>

<h1 align="center">Shorts Guard</h1>

<p align="center">유튜브는 그대로, 쇼츠만 건너뛰세요.</p>

<p align="center"><strong>Android 8.0+</strong> · <strong>AGPL-3.0-or-later</strong> · <strong>v0.2.2</strong></p>

Shorts Guard는 YouTube 쇼츠 화면을 감지하면 자동으로 뒤로 이동하는 Android 앱입니다. 일반 YouTube 영상과 Instagram 릴스에는 개입하지 않습니다.

## 주요 기능

- **YouTube 앱과 Chrome에서 쇼츠 감지.** YouTube 앱의 Shorts 플레이어와 Chrome의 `youtube.com/shorts` 경로를 확인합니다.
- **나만의 이미지 표시.** 이미지 한 장을 고르면 쇼츠를 감지할 때 화면 가운데에 1초간 표시합니다. 이 옵션은 기본적으로 꺼져 있습니다.
- **기기 안에서 처리.** 인터넷 권한 없이 동작하고 화면 내용과 방문 URL을 저장하거나 전송하지 않습니다.

## 설치 및 사용

[GitHub Releases](https://github.com/Glaysia/ShortsGuard/releases)에서 APK와 SHA-256 체크섬을 받을 수 있습니다. 현재 GitHub 저장소에 접근할 수 있는 계정이 필요합니다. F-Droid에는 아직 등록되지 않았습니다. 아래 [소스에서 빌드](#소스에서-빌드) 절차로도 APK를 만들 수 있습니다.

1. 빌드한 APK를 설치하고 **Shorts Guard**를 엽니다.
2. **설정 → 접근성 설정 열기 → Shorts Guard**에서 서비스를 켭니다.
3. 이미지 효과를 쓰려면 **갤러리에서 이미지 선택**으로 이미지를 고르고 **쇼츠 감지 시 이미지 1초 표시**를 켭니다.

사이드로드 앱이라 접근성 활성화가 막혀 있다면 Android의 **앱 정보**에서 해당 앱의 제한된 설정을 허용할 수 있는지 확인하세요.

## 지원 범위

| 환경 | 지원 상태 |
| --- | --- |
| YouTube Android 앱 | Shorts 탭에서 감지 및 뒤로 가기 요청을 실기기로 확인 |
| Chrome Android | 쇼츠 경로에서 감지 및 뒤로 가기 요청과 일반 영상 유지 확인 |
| 그 외 브라우저 · PWA | 실험적 지원. 앱이 노출하는 접근성 정보에 따라 달라지며 YouTube 독립 PWA는 미검증 |
| 선택 이미지 효과 | 기본 꺼짐과 YouTube 앱·Chrome에서 이미지 표시 확인. 정확한 표시 시간은 별도 측정하지 않음 |

접근성 서비스가 쇼츠 화면을 관찰한 뒤 동작하므로 짧게 화면이 보일 수 있습니다. YouTube 앱 업데이트나 브라우저 구성에 따라 감지 규칙을 수정해야 할 수 있습니다.

## 소스에서 빌드

필요한 도구는 **JDK**, **Android SDK Platform 35**, **Android SDK Build Tools 35.0.1**, **zip**입니다. 앱에 번들되는 외부 런타임 라이브러리는 없습니다.

```bash
ANDROID_JAR=/path/to/android-35/android.jar \
BUILD_TOOLS=/path/to/build-tools/35.0.1 \
JAVA_HOME=/path/to/jdk \
bash build.sh
```

결과물은 `dist/ShortsGuard.apk`에 생성됩니다. 이 스크립트는 로컬 테스트 키로 서명하며, 키는 저장소 밖에 보관합니다. 패키지 ID는 `cc.willbecat27.shortsguard`입니다.

F-Droid와 같은 배포 빌드에는 `bash build.sh --unsigned`를 사용합니다. 같은 SDK 설정을 사용하며, 키 없이 `dist/ShortsGuard-unsigned.apk`를 생성합니다.

## 기여

놓치는 쇼츠나 일반 영상 오탐을 발견하면 YouTube 앱 또는 브라우저 버전, Android 버전, 재현 순서를 이슈에 남겨주세요. 감지 규칙이나 번역을 개선하는 풀 리퀘스트도 환영합니다.

## 라이선스

[GNU Affero General Public License v3.0 or later (AGPL-3.0-or-later)](LICENSE)
