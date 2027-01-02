# YAPP 출석 Android

[YAPP](https://www.yapp.co.kr/)의 공식 출석 앱 Android 프로젝트입니다.

## 현재 상태

29개 Gradle 모듈의 공통 설정은 `build-logic` convention plugin으로 관리합니다. Hilt 앱 진입점과 Ktor API client·JSON 직렬화가 있고, 이번 주 세션과 현재 기수 일정 조회는 Domain·Data·Feature·App에 연결했습니다. 홈은 세션과 출석 인증 API를 사용하고 일정 탭은 현재 기수 세션을 조회합니다. 홈 사전 보고도 지각·조퇴·결석 선택과 사유 입력을 서버에 연결했습니다.

로그인·회원가입 UI는 별도 Feature입니다. Google Credential Manager ID Token과 원본 nonce를 YAPP native-authentication API에 보내고, `SIGNED_IN` 세션을 암호화 저장하거나 `SIGNUP_REQUIRED` 토큰으로 기존 회원가입 입력 흐름을 진행합니다. 가입 성공 시 세션을 저장하며, 승인 상태가 확인된 회원에게만 메인 화면을 엽니다. 대기·반려·미확인 상태에는 별도 안내를 제공하고 저장 세션 또는 푸시 진입 전에도 서버 승인 여부를 확인합니다. [서버 연결 확인 기록](docs/wiki/server-integration-notes.md)을 참고하세요.

홈 주간 공지와 게시판 목록·상세·읽음 확인은 사용자 공지 API에 연결했습니다. My는 사용자 출석 점수·커서 기반 이력 API를 연결했고, 이름은 인증 성공 응답에서 저장·복원하며 본인 프로필은 사용자 API를 조회합니다. 지각 면제권은 Figma UI를 유지하고 API 연결을 기다립니다. 문의는 YAPP 카카오톡 채널을 엽니다. 미확인 조회값은 `—`로 표시하고 진행률은 서버가 제공하는 시작/전체 세션 수로 계산하며 알림 토글은 설치별 선택을 저장하고 현재 기기의 푸시 등록·해제에 연결합니다. 설정의 로그아웃과 YAPP 통합 탈퇴는 Domain·Data·App에 연결했습니다. 홈은 일정·사전 보고·공지를 조율하고 코드 출석·팀 사진 출석·팀 출석 완료 확인·알림함 하위 모듈을 연결합니다. 게시판·My·일정은 각각 `:feature:board`, `:feature:my`, `:feature:schedule`로 분리되어 있으며 커뮤니티는 `:feature:community`에서 뒤풀이 투표와 정산 기능을 제공하며 App이 탭·설정·출석 내역·정산 이동을 관리합니다.

인증 세션의 HTTP 401 자동 갱신, 원래 요청 1회 재시도와 동시 갱신 중복 방지를 구현했습니다. Data가 Google 로그인·가입·세션 갱신 API를 연결하고, Network가 토큰 쌍 복원·교체와 인증 처리를 소유합니다. `:core:datastore`가 Keystore로 암호화한 토큰 쌍을 백업 제외 경로에 저장하며 API 환경별로 분리합니다.

YAPP access/refresh token 쌍은 암호화해 저장·복원하고, 인증 요청의 401은 세션 갱신 뒤 한 번 재시도합니다. 임시 테스트 백엔드·데이터 어댑터·SQL은 개발 버전에서 제거했습니다. 일정·출석 인증·세션 갱신·로그아웃·통합 탈퇴는 확인된 YAPP API 계약을 사용합니다. Firebase 푸시 기기 등록·수신을 연결했습니다. 팀 사진의 사용자용 팀원·사진 조회와 제출은 `:feature:home:team:verification`에서 연결합니다. 전체 팀 인증 목록은 `:feature:home:team:verifications`, 주차별 피드는 `:feature:home:team:verification-feed`에서 각각 관리합니다.

설정의 로그아웃과 회원 탈퇴는 Figma 확인 문구·진행·오류·재시도 흐름을 사용합니다. Figma에 없는 앱 버전·탈퇴 문의 이메일·확장 안내를 제거했고 알림 토글은 현재 기기의 수신 선택을 저장하며 서버 성공 뒤 반영합니다. 계정 전체 설정이나 다른 기기의 수신 여부는 바꾸지 않습니다. 탈퇴 API는 모든 기수 회원 자격과 세션을 종료하고 개인정보를 비식별화하는 통합 탈퇴입니다. 서버 응답이 성공한 경우에만 로컬 세션을 지우고 로그인 화면으로 이동합니다. 제품 정책은 [MEM-04](https://github.com/YAPP-admin/yapp-plus-policy/blob/main/members.md)의 기준을 확인합니다.

## 아키텍처와 모듈

인증된 API의 401 갱신과 원래 요청 1회 재시도, 동시 갱신 공유를 구현했습니다. Data의 인증·가입·갱신 API와 DTO, DataStore 토큰 저장소를 App singleton으로 조립하며, `:core:datastore`는 토큰 쌍을 암호화해 저장·복원합니다. 저장소 프로세스 재시작 검증 방법은 [모듈 구조](docs/wiki/module-structure.md#인증-세션-자동-검증)에 있습니다.

MVVM + 단방향 상태 흐름(UDF)을 사용하고, 비즈니스 규칙은 필요한 범위의 Clean Architecture로 분리합니다.
현재 29개 Gradle 모듈과 build-logic 설정, 디자인시스템 공통 표현과 직군 프로필 아바타, `:core:ui`의 공통 ViewModel 및 날짜/시간 포맷터 리소스, `:core:preview`의 재사용 Preview 데이터가 준비되어 있습니다. 시작 시 저장된 로그인 정보 확인은 `:feature:splash`, 로그인은 `:feature:login`, 가입 입력·단계·상태는 `:feature:signup`이 소유합니다. App은 Navigation Compose 2.10.2의 타입 기반 목적지와 Google ID 토큰 콜백을 조립하고, 메인 탭 내비게이션·선택 상태와 설정 화면 이동 상태도 소유합니다. 가입 단계와 입력값은 Feature의 `SignUpViewModel` 및 `SavedStateHandle`로 유지·복원합니다. 구현 상태와 모듈별 책임은 [Wiki 모듈 구조](docs/wiki/module-structure.md), 의존성 방향과 라이브러리 선택은 [Wiki 아키텍처](docs/wiki/architecture.md)에서 확인합니다. 출석 모델·정책·Repository·UI와 API 호출은 확정된 요구사항에 따라 구현합니다.

## 프로젝트 지식

[공용 정책 레포](https://github.com/YAPP-admin/yapp-plus-policy)는 제품 정책의 기준입니다. [YAPP LLM Wiki](docs/wiki/README.md)는 Android 아키텍처, 설계 패턴, 코딩 규칙과 구현 확인 기록을 관리합니다. 제품 정책은 복사하지 않고 정책 ID로 참조하며, Android 개발 규칙 변경은 분야별 문서와 [결정 기록](docs/wiki/decisions.md)에 함께 반영합니다. 아직 공식화되지 않은 재사용 지식은 [후보함](docs/wiki/inbox/README.md)에서 사용 근거를 검토합니다. Codex의 세션 갱신 절차는 [AGENTS.md](AGENTS.md)에 있습니다.

## 공용 정책 준비

제품 정책을 사용하는 작업 전에 프로젝트 루트에서 준비합니다. `.policy/`는 Git에서 제외하며 제품 저장소에 정책 본문을 복사하지 않습니다.

```bash
git clone https://github.com/YAPP-admin/yapp-plus-policy.git .policy
git -C .policy pull --ff-only
```

매 작업 시작 시 `git -C .policy pull --ff-only`로 갱신하고, `.policy/README.md`의 키워드 표에서 필요한 파일을 골라 관련 정책과 반영 상태·확인 항목을 읽습니다. 갱신에 실패하면 이를 알리고, 정책이 없거나 충돌하는 항목은 추측하지 않습니다. 새 worktree에서도 `.policy/` 클론이 필요합니다.

## 개발 환경

- Android Studio와 Android SDK 37
- JDK 25 (Gradle daemon JVM 설정으로 자동 선택)
- Kotlin 2.2.10, Android Gradle Plugin 9.4.0, Gradle 9.6.0
- minSdk 24, targetSdk 37

Android Studio에서 프로젝트 루트를 열고 Gradle 동기화를 실행합니다. 로컬 SDK 경로는 `local.properties`에 설정하며 이 파일은 Git에서 제외됩니다.

## 빌드

```bash
./gradlew :app:assembleDebug :app:assembleRelease
```

Release App Bundle 생성:

```bash
./gradlew :app:bundleRelease
```

FCM 연동에 사용할 Android 설정은 Firebase 콘솔에서 빌드별 앱 ID로 받아 아래 경로에 둡니다. 설정 파일은 Git에서 제외합니다.

| 빌드 | Firebase 프로젝트 | Android 앱 ID | 설정 파일 |
| --- | --- | --- |
| Debug | `yappplus-dev` | `com.yapp.plus.debug` | `app/src/debug/google-services.json` |
| Release | `yappplus-prod` | `com.yapp.plus` | `app/src/release/google-services.json` |

Google OAuth Android 클라이언트도 패키지명과 서명 SHA-1에 맞게 등록합니다. 디버그 앱은 `com.yapp.plus.debug`와 debug 서명 키를 사용합니다. 설정 파일이 없어도 경고와 함께 빌드할 수 있습니다.

전체 모듈 설정과 연결을 검증합니다.

```bash
./gradlew :domain:build assembleDebug lintDebug
```

단위 테스트는 다음 명령으로 실행합니다.

```bash
./gradlew :app:testDebugUnitTest
```

네임스페이스는 `com.yapp.plus`입니다. Debug는 `com.yapp.plus.debug` / `YAPP+ (Debug)`, Release는 `com.yapp.plus` / `YAPP+`를 사용해 두 앱을 같은 기기에 설치할 수 있습니다. 비공개 테스트는 기존 `release/v1.0.1` 브랜치와 같은 Play 앱을 사용하며 실제 개발은 `develop`에서 이어갑니다. 자세한 절차는 [CONTRIBUTING.md](CONTRIBUTING.md)를 따릅니다.

### Android QA · Compose UI

PR을 열거나 새 커밋을 올리면 [Android QA](.github/workflows/android-qa.yml)가 기존 Android CI와 별도로 실행됩니다. 기본 브랜치에 워크플로가 반영되면 저장소 쓰기 권한이 있는 팀원은 GitHub의 **Actions → Android QA → Run workflow**에서 브랜치를 골라 실행할 수 있습니다. **Compose UI (API 36) → Run Compose UI tests**에서 결과를 확인합니다.

계정이나 Firebase 설정 없이 Debug 앱에서 세 클래스의 화면 상태와 콜백 15개를 확인합니다. 실제 로그인·서버 통신과 화면에서 ViewModel까지의 연결은 검증 범위에 포함되지 않습니다. CI는 API 36, 한국어, 서울 시간대, 1080×2400, 420dpi의 에뮬레이터 한 대를 사용합니다.

로컬에서는 같은 설정의 테스트 전용 에뮬레이터를 먼저 켜고 `adb devices`에 표시된 에뮬레이터 ID를 지정합니다. Gradle이 Debug 앱과 테스트 APK를 설치하고 테스트 후 제거하므로 개인 데이터가 있는 기기는 사용하지 않습니다.

```bash
python3 scripts/qa/compose_smoke.py --serial emulator-5554
```

대상을 바꿀 때는 테스트 클래스의 [`@ComposeSmoke`](app/src/androidTest/java/com/yapp/plus/navigation/ComposeSmoke.kt)와 [예상 메서드 목록](scripts/qa/compose_smoke.py)을 함께 확인합니다. Gradle이 성공해도 이번 실행의 JUnit XML에서 누락·생략·중복·예상 밖 테스트가 발견되면 검사가 실패합니다.

### Debug 푸시 검증

`./gradlew :app:processDebugGoogleServices --rerun`에서 `File google-services.json is missing.`이 나오면 위 표의 Debug 경로에 `yappplus-dev`의 `com.yapp.plus.debug` 설정을 저장합니다. 파일이 빠진 APK에서는 Firebase 초기화가 실패해 푸시 기기를 등록할 수 없습니다.

1. `./gradlew :app:assembleDebug`로 빌드하고 실기기에 `YAPP+ (Debug)`를 설치합니다.
2. 로그인하고 Android 앱 알림과 `YAPP 알림` 채널을 허용합니다. Logcat에서 `FirebaseApp initialization successful`와 `PUT /api/users/me/notification-devices/{installationId}`의 `204 No Content` 응답을 확인합니다.
3. 앱을 백그라운드로 보냅니다. `yappplus-dev` 콘솔의 **Messaging**에서 알림 제목과 본문을 작성합니다. **테스트 메시지 전송**에 등록 요청의 `{installationId}`를 입력하고 실기기의 알림에 작성한 메시지가 표시되는지 확인합니다.

## 기여

브랜치 생성, PR 대상, 릴리즈 절차는 [기여 및 Git Flow 규칙](CONTRIBUTING.md)을 따릅니다.

모든 PR의 추가·삭제 줄 수 합은 **800 이하**로 제한합니다. 개발 PR은 `ui/ux`·`data`·`domain`·`feat`별로 나누고 영역 라벨 하나를 붙입니다. `PR policy` 필수 검사가 변경량, 라벨, 한국어 제목과 유형 접두어 사용 여부를 확인합니다.

## Codex 슬래시 커맨드

이 저장소의 [Codex 설정](.codex/config.toml)은 새 세션의 모델을 `gpt-6-luna`, 추론 수준을 `max`로 지정합니다. 프로젝트를 신뢰한 Codex 세션에서 적용되며, 세션에서 명시적으로 선택한 모델이 있으면 그 선택이 우선합니다.

커맨드 원본은 `.codex/prompts/`에 보관합니다. Codex의 사용자 정의 프롬프트는 사용자 홈의 `prompts` 폴더에서 로드하므로, 저장소를 받은 뒤 다음 명령으로 설치하고 새 채팅을 열거나 Codex를 다시 시작합니다.

```bash
python3 scripts/install_codex_prompts.py
```

| 커맨드 | 용도 | 예시 |
| --- | --- | --- |
| `/prompts:yapp-commit` | 변경 검토·검증·커밋 | `/prompts:yapp-commit ISSUE=1 TYPE=chore` |
| `/prompts:yapp-issue` | 중복 확인·이슈 생성 | `/prompts:yapp-issue TYPE=bug TITLE="로그인 오류" DETAILS="재현 방법..."` |
| `/prompts:yapp-pr` | 대상 브랜치·800줄 제한·영역 확인·PR 생성 | `/prompts:yapp-pr ISSUE=1 AREA=build TITLE="Codex 슬래시 커맨드 추가"` |

설치된 파일을 원본에 맞춰 갱신하려면 `python3 scripts/install_codex_prompts.py --force`를 실행합니다. 사용자 정의 프롬프트는 명령을 실행할 때 현재 세션의 모델을 자동으로 바꾸지 않습니다.

OpenAI Docs는 사용자 정의 프롬프트를 더 이상 권장하지 않지만, 명시적인 `/prompts:<이름>` 명령을 위해 이 형식을 사용합니다. Codex가 명령을 읽지 못하면 새 채팅에서 다시 시도하거나 Codex를 재시작합니다.

## 프로젝트 개발 스킬

검토·승인한 1~35번 규칙은 Wiki에 보관하고 `.agents/skills/`에서 작업별로 연결합니다. [AGENTS.md](AGENTS.md)의 안내에 따라 적용하거나 아래 이름으로 요청할 수 있습니다.

| 스킬 | 적용 범위 |
| --- | --- |
| [$yapp-architecture](.agents/skills/yapp-architecture/SKILL.md) | 계층 책임·의존성 방향 |
| [$yapp-coding-conventions](.agents/skills/yapp-coding-conventions/SKILL.md) | Kotlin 서식·가시성·함수·이름·리소스 |
| [$yapp-design-patterns](.agents/skills/yapp-design-patterns/SKILL.md) | Route/Content·상태·요청·Repository·화면 이동 |
| [$yapp-module-structure](.agents/skills/yapp-module-structure/SKILL.md) | 파일·패키지 배치와 모듈 추가·검증 |
| [$yapp-consistency-review](.agents/skills/yapp-consistency-review/SKILL.md) | Figma·iOS·서버·API 문서·Notion·Linear와 Android의 기능별 정합성 검토 |

[.editorconfig](.editorconfig)에 기본 서식과 Kotlin 최대 줄 길이 100자를 기록했습니다.
포맷터와 정적 분석 플러그인은 별도로 선택합니다.


### 수정된 홈 화면

홈은 이번 주 세션·달력·출석 코드 입력/완료 흐름을 표시하고, 출석 검증은 YAPP API를 사용합니다. 보고 UI와 주간 공지·게시판 목록·상세·읽음은 서버 API를 사용합니다. 홈 알림함에서 받은 알림을 확인하고 공지 상세를 열 수 있습니다. 별도 출석 점수 메뉴는 숨깁니다. 목표 동작은 [출석 정책](https://github.com/YAPP-admin/yapp-plus-policy/blob/main/attendance.md)의 정책 ID와 반영 상태를 확인하고, 작업 기록은 [#82](https://github.com/YAPP-admin/yapp-plus-android/issues/82)를 참고합니다.

`:feature:community:gathering`은 소모임 목록·참여자·활동 인증 조회, 좋아요와 본인 글 삭제를 개발 API에 연결합니다. Release는 기존 준비 중 화면을 유지합니다. 신규 인증 등록·편집·댓글 변경은 후속 범위입니다. [작업 #268](https://github.com/YAPP-admin/yapp-plus-android/issues/268) · [검증 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-12-22-gathering-api.md).

`:feature:community:impromptu`에는 상태·콜백 기반 번개 상세·생성 폼과 사진 슬롯·고정 버튼·독립적인 조회 상태, 컴포넌트별 Preview를 준비했습니다. 실제 요청·이동은 후속입니다. [작업 #441](https://github.com/YAPP-admin/yapp-plus-android/issues/441) · [화면 검증](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2027-01-01-impromptu-detail-screen.md).
