---
authority: canonical
status: active
last_verified: 2026-12-09
---

# 모듈 구조

실제 등록 여부는 [settings.gradle.kts](../../settings.gradle.kts)에서 확인합니다. 계층 경계는 [아키텍처](architecture.md)를 따릅니다.

Feature 모듈은 `feature/<기능>`과 `com.yapp.plus.feature.<기능>` 경로를 사용합니다. 홈과 커뮤니티의 하위 모듈은 각각 `feature/home/<기능>`, `feature/community/<기능>`에 두며, 중간 `main` 그룹은 두지 않습니다. [DEC-0111](decisions.md#dec-0111--feature-모듈의-main-중간-경로-제거).

| 모듈 | 패키지 기준 | 현재 상태 또는 추가 시점 |
| --- | --- | --- |
| `:app` | `com.yapp.plus` namespace; Debug `com.yapp.plus.debug` / `YAPP+ (Debug)`, Release `com.yapp.plus` / `YAPP+` | 앱 진입점·세션 복원에 따른 시작 목적지·Google 인증 결과와 가입 이동·토큰 갱신 거절 처리와 내비게이션·YAPP Data 조립·토큰 저장/갱신·탭 내비게이션·Firebase 푸시 등록과 공지 이동·기기별 알림 ViewModel과 Android 권한 조율 |
| `:core:designsystem` | `com.yapp.plus.core.designsystem` | 테마·공통 컴포넌트·인증 공통 표현·My와 커뮤니티가 공유하는 직군 프로필 아바타 구현됨 |
| `:core:ui` | `com.yapp.plus.core.ui` | 홈·게시판·일정이 공유하는 `BaseViewModel`, 요청 실행·일회성 이벤트 Channel과 생명주기 기반 `ObserveAsEvents`, 공통 날짜/시간 DateFormatter, 팀 인증 목록·피드 공용 UI 구현됨 |
| `:core:preview` | `com.yapp.plus.core.preview` | debug 전용 범용 Preview provider·입력 fixture 구현됨 |
| `:feature:home` | `com.yapp.plus.feature.home` | 이번 주 세션·사전 보고·주간 공지 화면과 요청을 조율; 팀 사진 출석·팀 출석 완료 확인·코드 출석 모듈을 조립하고 초기 일정·공지 조회 및 팀 세션 홈 재진입 시 일정 갱신을 관리 |
| `:feature:home:attendance` | `com.yapp.plus.feature.home.attendance` | 코드 출석 입력·위치 검증·완료 화면 및 애니메이션 컴포넌트 구현됨; Home 및 App에서 연결 |
| `:feature:home:notification` | `com.yapp.plus.feature.home.notification` | 알림함 목록·페이지네이션·새로고침 및 세션/공지/정산 클릭 이동 ViewModel·UI 구현됨; App에서 연결 |
| `:feature:home:team:verification` | `com.yapp.plus.feature.home.team.verification` | 내 팀 출석 조회·팀원/사진 제출·열람의 화면·상태·리소스를 소유하고 홈이 전달한 상태와 콜백으로 개인 승인·결석·반려 결과 시트를 연결 |
| `:feature:home:team:verifications` | `com.yapp.plus.feature.home.team.verifications` | 팀별 인증 현황·기수별 승인 사진 목록과 홈 배너; App 내비게이션으로 연결 |
| `:feature:home:team:verification-feed` | `com.yapp.plus.feature.home.team.verificationfeed` | 주차별 승인 인증 피드 화면·상태·개별 게시물; App 내비게이션으로 연결 |
| `:feature:home:approval` | `com.yapp.plus.feature.home.approval` | 팀 출석 결과 안내의 사용자·세션별 사진 ID와 개인 결과의 노출 이력을 Domain 저장소를 통해 관리하고 Route로 홈에 제공 |
| `:feature:schedule` | `com.yapp.plus.feature.schedule` | 현재 기수 일정 API Route·ViewModel·UI 매핑 및 일정 화면·모델 구현됨; App에서 연결 |
| `:feature:board` | `com.yapp.plus.feature.board` | 공지 분류·커서 목록·Markdown 상세·과제·첨부 이미지·읽음 확인 API 연결 |
| `:feature:community:gathering` | `com.yapp.plus.feature.community.gathering` | 개발 빌드의 소모임 목록·참여자·주차별 활동·인증 상세·사진·댓글 조회와 좋아요·본인 글 삭제 |
| `:feature:community:impromptu` | `com.yapp.plus.feature.community.impromptu` | 번개 상세 화면·정보·참여자·오픈카톡·사진 슬롯·고정 버튼과 독립적인 조회 상태·debug Preview; 생성 폼과 사진·날짜 선택 콜백; 실제 요청·이동은 후속 |
| `:feature:community` | `com.yapp.plus.feature.community` | 뒤풀이 목록 및 공유 커뮤니티 UI |
| `:feature:community:afterparty` | `com.yapp.plus.feature.community.afterparty` | 뒤풀이 상세·참석 응답·참석자 목록·홈 배너 |
| `:feature:community:settlement` | `com.yapp.plus.feature.community.settlement` | 정산 상세·납부·작성·수정·영수증 |
| `:feature:community:my-settlement` | `com.yapp.plus.feature.community.mysettlement` | MY 정산 내역 |
| `:feature:my` | `com.yapp.plus.feature.my` | Figma 요약·규칙·별도 이력 UI, 출석 점수·커서 조회 ViewModel·오류 재시도; 본인 프로필 조회·세션 이름 대체 표시; 미확인 면제권 UI 유지; 이용 문의는 App에서 카카오톡 채널 연결 |
| `:feature:setting` | `com.yapp.plus.feature.setting` | 약관·기기별 알림 상태/오류/권한 안내 UI·Figma 로그아웃/회원 탈퇴 확인·진행·오류 재시도 UI; 앱 버전·확장 안내 제거; 로그아웃·통합 탈퇴를 요청하고 성공 시 App 완료 콜백 호출 |
| `:feature:splash` | `com.yapp.plus.feature.splash` | Compose 스플래시·로그인 전 최소 빌드 판정·필수 업데이트 안내와 저장된 로그인 정보 확인 |
| `:feature:login` | `com.yapp.plus.feature.login` | Google Credential Manager ID 토큰·원본 nonce 획득, nonce 해시·취소·중복 요청·인증 오류 재시도 |
| `:feature:signup` | `com.yapp.plus.feature.signup` | 가입 토큰을 받아 이름·휴대폰 입력·검증·서버 제출·완료 상태를 관리; 입력은 복원하고 토큰은 메모리 전용 |
| `:domain` | `com.yapp.plus.domain` | 순수 Kotlin/JVM·Coroutines Flow; 인증·세션 Repository 계약과 인증/세션 작업 결과, 일정·출석 계약·가입 입력 값 객체; 사용자 출석 조회·이름·공지·사진·기기·알림 선택 Repository 계약과 Data 구현 연결; `impromptu`의 번개 상세·생성 선행 모델, 참여·취소 Repository·실패 계약과 공유 생성 입력 검증 |
| `:data` | `com.yapp.plus.data` | Google OIDC 인증·회원가입·로그아웃·통합 탈퇴·세션 갱신 및 YAPP 일정·출석·공지·팀 사진·푸시 기기 어댑터와 Repository, 이름·토큰 암호화 저장 및 알림 선택 로컬 저장 연결; `impromptu`의 번개 상세·생성·참여·취소 Repository·원격 API·사진 업로드·공유 입력 검증과 Hilt 등록 |
| `:core:network` | `com.yapp.plus.core.network` | Ktor HTTP client·JSON·환경별 base URL·debug 로그·토큰 복원/교체 조율·401 갱신 및 중복 방지 구현; API DTO는 `:data` 소유 |
| `build-logic` | Gradle convention plugins | 별도 included build; 앱 모듈이 아님 |
| `:core:datastore` | `com.yapp.plus.core.datastore` | DataStore 세션 레코드·Keystore 암호화·백업 제외 파일 저장과 별도 기기 알림 선택 저장 구현됨; Data에서 사용 |

Gradle 모듈의 공통 설정은 `build-logic` convention plugin으로 관리합니다. App은 Hilt 진입점을 가지며, 공통 HTTP client는 `:core:network/di`, 기능별 DataSource·Repository 바인딩은 `:data/di`에서 관리합니다. `:core:network`는 Ktor Android client, JSON 직렬화, 환경별 base URL과 인증·세션 갱신 조율을 제공합니다. `:data`는 Network의 영구 저장 계약을 `:core:datastore`에 연결합니다. 저장된 최신 토큰 쌍은 첫 인증 요청 전에 복원합니다. 세션 일정 조회의 Domain 계약, `:data`의 DataSource·DTO 매핑·Repository 구현, 홈·일정 Feature의 ViewModel·UI 변환이 연결되어 있습니다. Domain과 Data의 기능별 분리는 규모와 의존 관계에 따라 결정합니다.

코드 출석의 위치 검증은 `:domain`의 `SessionDistanceRepository`와 `:data`의 Android 위치 어댑터를 Data Hilt 모듈에서 연결합니다. `:feature:home`의 출석 코드 Route가 위치 권한과 화면 생명주기를 다루고 ViewModel이 현재 시도의 위치 조회와 코드 제출을 조율합니다.

개발 버전은 YAPP 서버의 Google 네이티브 인증·회원가입·로그아웃·통합 탈퇴·일정·출석 인증·보고 어댑터를 App Hilt에 연결합니다. 서버에 확인된 계약만 DataSource·DTO로 구현합니다. My 출석 점수·이력 조회를 인증 client에 연결했습니다. 공지와 사전 보고 화면 및 인증 응답 이름을 연결했습니다. Firebase 푸시의 기기 등록·수신은 App에 연결했습니다. 팀 사진 업로드·제출 어댑터를 조립했습니다. 홈은 사용자용 팀원·사진 조회와 팀 사진 제출에 연결했습니다. My 본인 프로필과 문의 링크는 연결했으며 지각 면제권은 미확인 계약의 연결만 비워 둡니다. 기기별 알림 선택은 DataStore에 저장하고 App에서 Firebase 및 서버 기기 등록·해제와 연결합니다.

Login Feature는 Google Credential Manager의 ID 토큰과 nonce를 메모리의 App 콜백으로 전달합니다. App은 YAPP 인증 결과를 해석해 세션을 저장하거나 Signup Feature로 이동합니다. Signup Feature는 가입 토큰을 저장하지 않고 이름·휴대폰 입력, E.164 검증, 서버 제출·완료 전환과 내부 뒤로 가기·입력 복원을 소유합니다. 시작 시 Splash 화면이 저장된 로그인 정보를 확인해 메인 또는 로그인 콜백을 호출하고, App이 목적지를 연결합니다.

App은 다섯 탭과 공지·뒤풀이·정산 ID 기반 화면 이동, 설정 화면 이동을 소유합니다. 홈과 일정의 ViewModel은 Repository 결과를 표시하고 예시 값은 `src/debug` Preview에서만 사용합니다. My ViewModel은 출석 점수와 이력 API 요청·페이지·오류를 관리하며, 별도 이력 화면 이동은 App의 저장 가능한 상태입니다. 기능별 화면은 Preview와 테스트에서 독립적으로 확인합니다.

임시 비공개 테스트 구현은 `release/v1.0.1`에 보존합니다. 브랜치 운영은 [CONTRIBUTING.md](../../CONTRIBUTING.md)를 따릅니다.

## 파일 배치

- Android 모듈의 Kotlin 소스는 `src/main/java/<패키지 경로>/`에 둡니다. 순수 Kotlin/JVM Domain 소스는 `domain/src/main/kotlin/<패키지 경로>/`에 둡니다.
- 단위 테스트는 `src/test/`, 기기 테스트는 `src/androidTest/`의 해당 패키지에 둡니다.
- App에는 Android 진입점·전체 내비게이션·객체 조립을, Feature에는 화면·ViewModel·UiState와 기능별 UI 변환을 둡니다.
- Domain에는 모델·정책·Repository 계약·필요한 UseCase를, Data에는 Repository 구현·DataSource·DTO·Domain 변환을 둡니다.
- Domain은 기능별로 묶고 그 안에서 `model`, `repository`를 나눕니다. 별도 정책이나 UseCase가 있는 기능만 `policy`, `usecase`를 둡니다. 뒤풀이와 정산은 `afterparty`, `settlement`로 분리하고, 공통 결과, 시간대, 여러 기능이 사용하는 사진 MIME 타입은 각각 `result`, `time`, `media`에서 관리합니다.
- 각 Android 모듈의 Hilt 의존성 주입 파일(`@Module`, `@Binds`, `@Provides` 선언 등)은 모듈 루트의 `di/` 패키지에 둡니다. 예를 들어 App은 `com.yapp.plus.di`, 로그인 Feature는 `com.yapp.plus.feature.login.di`를 사용합니다.
- 독립 UI 컴포넌트 구현은 모듈 루트의 `components/` 패키지에 둡니다. 필요하면 `components/auth/`, `components/button/`처럼 하위 패키지로 구분합니다. Route·Screen과 화면 상태 변환은 Feature의 기능 패키지에 두고 `components/`와 분리합니다.
- Designsystem의 테마는 `core/designsystem/src/main/java/com/yapp/plus/core/designsystem/theme/`에 있습니다. 공통 컴포넌트도 이 모듈의 `components/`에서 관리합니다.
- My와 커뮤니티 정산에서 공유하는 직군 프로필 아바타 VectorDrawable은 `core/designsystem/src/main/res/drawable/graphic_profile_avatar_*.xml`에 둡니다. `UserPosition`의 아바타·문자열 리소스 매핑은 `:core:ui`의 `mapper`에 두고, 게시판 과제의 직군 라벨에도 같은 매핑을 사용하고, 미확인 직군의 기본 표시는 각 화면에서 결정합니다.
- 인증의 공통 표현은 Designsystem의 `components/auth/`에 둡니다. 표시값과 콜백만 받고 Feature 상태·목적지·인증 정책을 알지 못합니다. 기능별 문구·로그인 공급자 로고·상태 변환은 Feature가 소유합니다.
- 모든 수동 정의 문자열 리소스(Feature 전용 문구 포함)는 `:core:designsystem/src/main/res/values/`에서 기능별 XML로 관리합니다. 동일 이름 충돌을 피하고, Feature는 Designsystem R.string을 참조합니다. 자동 생성 리소스는 생성 모듈에 둡니다. [DEC-0135](decisions.md#dec-0135--문자열-리소스의-designsystem-중앙화).
- Preview 전용 소스·리소스는 각 모듈의 `src/debug/`에 두며, Preview 문자열은 `:core:designsystem/src/debug/res/values/`에 둡니다. Preview 패키지 경로는 대응하는 `components/` 하위 경로와 맞춥니다. `:core:preview`도 debug 소스에만 provider·fixture를 제공하며 Designsystem·Feature·Domain·Data·Navigation에 의존하지 않습니다. 소비 모듈은 필요한 경우에만 `debugImplementation(project(":core:preview"))`으로 연결합니다. `src/main`은 debug 타입을 참조하지 않고 앱 release 의존성 그래프에 Preview 모듈을 포함하지 않습니다.
- 사용자 문구는 Designsystem의 기능별 문자열 XML에 둡니다.
- 범용 파일·모듈을 미리 만들지 않습니다. 여러 사용처의 실제 공통 책임이 확인되면 공통화합니다.

## 모듈 변경 절차

모듈을 추가하거나 옮길 때 실제 책임·사용처·계약·호출부를 확인합니다. 파일·패키지를 배치하고 `settings.gradle.kts`에 등록한 뒤 [아키텍처의 의존성 방향](architecture.md)과 App의 객체 조립을 확인합니다. 재사용할 Fake·테스트 도구는 필요할 때 테스트 의존성으로만 연결합니다. 영향받는 모듈과 호출부를 검증하고 이 문서, `AGENTS.md`, `README.md`의 상태를 함께 갱신합니다. 없는 모듈이나 검사 도구의 명령을 실행했다고 보고하지 않습니다.

## 인증 세션 자동 검증

- App 내비게이션 UI 테스트는 debug 전용 Hilt 진입점 `NavigationTestActivity`를 사용합니다. 일반 `ComponentActivity`는 Hilt ViewModel을 생성하지 못하며 이 테스트 Activity는 release 소스에 포함하지 않습니다.

- `SplashViewModelTest`는 저장된 로그인 정보 확인의 대기·성공·실패를 검증하고, `SettingsViewModelTest`는 중복·교차 요청, 성공·실패·재시도·취소를 검증합니다.
- `AccountDeletionUiTest`는 탈퇴 확인·복원·진행·오류 재시도를 확인합니다. `SessionOperationNavigationUiTest`는 YAPP API 응답을 모의해 설정 성공과 갱신 거절 후 로그인 복귀 및 메인 백 스택 정리를 확인합니다.
- `MyPageUiTest`, `ConnectedApisUiTest`, `UnconnectedFeaturesUiTest`, 위 두 테스트 클래스와 `ReleaseDesignUiTest.settingsActionsRemainReachableOnCompactScreen`을 함께 실행해 API 35에서 UI 테스트 18건을 통과했습니다. 공지의 명시적 읽음 확인, 보고 선택·사유, 이름 표시와 미확인 회원 필드, My 내역·규칙·빈 화면·재시도를 검증합니다. 화면 데이터와 제출 콜백은 테스트 대역입니다.

- Network의 `TokenStorePersistenceTest`와 `RestoredSessionAuthenticationTest`는 저장소 재생성 후 복원, 첫 요청의 복원 대기, 401 갱신·재시도, 동시 20개 요청의 갱신 1회 공유, 저장 실패·취소와 세션 교체 경계를 검증합니다. `SessionAuthenticationTest`는 원래 요청의 method·body·query·headers 보존과 기존 인증 경계를 검증합니다.
- Data의 `SessionRestartInstrumentedTest`는 실제 `SessionTokenLocalDataSource`·DataStore·Android Keystore를 사용합니다. 테스트 APK에서 토큰 회전 저장 → 프로세스 종료 후 복원·삭제 → 다시 종료 후 빈 세션 복원을 검증합니다. 테스트 토큰은 가짜 값이고 일반 앱의 세션 파일이나 실제 서버를 사용하지 않습니다.
- 프로세스 검증은 아래 스크립트가 세 단계를 각각 별도 instrumentation 프로세스로 실행하고 PID가 서로 다른지 확인합니다. 명시적인 단계 인자가 없는 일반 instrumentation 실행에서는 해당 세 단계가 생략됩니다. `adb`가 PATH에 없으면 스크립트의 `--adb` 옵션으로 경로를 전달합니다.

```bash
./gradlew :core:network:testDebugUnitTest :data:testDebugUnitTest :data:installDebugAndroidTest
python3 scripts/verify_session_restart.py --serial emulator-5554
```

기기 serial은 실행 중인 기기의 값으로 바꿉니다. 실제 YAPP 서버의 초기 세션·토큰 회전 검증에는 별도의 유효한 테스트 토큰 쌍이 필요합니다.
