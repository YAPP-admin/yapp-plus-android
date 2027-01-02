---
authority: canonical
status: active
last_verified: 2026-12-09
---

# 설계 패턴

계층 경계는 [아키텍처](architecture.md), Kotlin 서식은 [코딩 컨벤션](coding-conventions.md)을 따릅니다.

## Route와 Content

- Route는 ViewModel 연결, 생명주기에 맞춘 상태 수집과 App이 제공하는 화면 이동 콜백 연결을 처리합니다.
- 홈 하위 모듈의 Route는 해당 모듈이 소유한 ViewModel을 `hiltViewModel()`로 직접 가져옵니다. 홈은 하위 Route에 필요한 화면 입력과 콜백을 전달합니다.
- 팀 출석 결과 안내 Route는 본인 프로필의 사용자 ID를 기준으로 노출 이력을 읽고 실제 시트가 펼쳐진 시점에 저장합니다. 홈이 팀 출석 Route에 시트 표시 가능 여부와 노출 이력·콜백을 전달합니다. 이력은 사용자·세션별 최신 사진 ID와 개인 결과만 보존합니다. [DEC-0136](decisions.md#dec-0136--홈-팀-출석-결과-안내의-ios-동작-일치).
- Content는 상태와 콜백을 받아 화면을 그립니다. 하위 UI 컴포넌트는 Repository·DataSource를 호출하거나 화면 이동을 직접 조립하지 않습니다.
- 펼침 여부 같은 일시적인 UI 상태는 Composable에서, 업무 처리·공유·복원이 필요한 화면 상태는 ViewModel에서 관리합니다.
- 공통 텍스트·버튼·색상·타이포그래피는 Designsystem에서 제공하고 반복되는 변형은 공통 컴포넌트의 variant로 추가합니다.
- 버튼과 클릭 가능한 행·탭·선택 컨트롤에는 리플을 표시하지 않습니다. Designsystem의 `noRippleClickable`, `noRippleSelectable`, `noRippleToggleable`로 Compose 동작과 접근성 정보를 유지합니다. 클릭 가능한 Material3 Surface는 `YappClickableSurface`를 사용하고 다른 Material3 버튼은 해당 컴포넌트에 `WithoutRipple`을 적용합니다.

## Preview

- 컴포넌트별 Preview를 `src/debug`에 두고 화면 연결 없이 표시값과 콜백으로 렌더링합니다.
- enum 전체 값은 `:core:preview`의 `EnumPreviewParameterProvider`를 상속해 제공합니다. 입력 예시는 `TextInputPreviewParameterProvider`의 범용 fixture를 재사용하고 필요한 예시 값을 전달할 수 있습니다.
- 범용 fixture는 UI 라이브러리의 상태 타입·Feature enum·업무 검증 규칙을 포함하지 않습니다. fixture를 실제 UI 상태로 바꾸는 책임은 소비 모듈의 debug Preview에 둡니다.

## ViewModel과 요청

- 흐름은 `사용자 입력 → ViewModel → Repository/UseCase → UiState → Compose`입니다.
- 앱과 Feature의 ViewModel은 `BaseViewModel`의 읽기 전용 `uiState`와 `updateState`를 사용합니다. Activity·Context는 보관하지 않습니다.
- 로딩·실패·재시도 상태를 명시합니다. 여러 요청이 있는 화면에서는 요청별 상태와 중복 요청 처리 방식을 정합니다.
- 홈의 첫 조회는 이번 주 세션과 주간 공지를 병렬로 요청합니다. 같은 ViewModel에서 홈에 다시 진입하거나 포그라운드로 돌아오면 팀 세션의 이번 주 일정만 기존 화면을 유지하며 갱신합니다. 당겨서 새로고침하면 일정·공지를 병렬로 다시 요청합니다. 일정·공지 요청은 각각 재시도합니다. 팀 출석 ViewModel은 성공한 일정 조회의 리비전이 바뀌면 같은 세션·개인 출석 상태라도 사진을 갱신하며, 활성 제출·열람 흐름을 방해하지 않습니다. 재조회 실패 중에는 오래된 결과 시트를 새로 표시하지 않습니다. My는 본인 프로필과 출석 점수를 병렬로 요청하고, 출석 내역 화면에 진입할 때 첫 이력 페이지를 함께 조회합니다. 각 화면은 초기 요청이 끝날 때까지 로딩 표시를 하나만 보여 줍니다. 요청별 실패·재시도와 이력 페이지 조회 상태는 각각 유지합니다.
- 홈은 주간 세션의 선택 필드 `attendanceDisplayStatus`를 달력과 출결 표시의 우선 판정으로 사용합니다. 인증 가능 여부와 팀 사진 흐름에는 기존 `attendanceStatus`를 사용합니다. 필드가 없거나 미지원 값이면 정규 세션이 시작한 뒤 `CHECKED_IN`, `NOT_OPEN`, `ABSENT` 상태에서 기존 본인 출석 이력 조회로 호환합니다. 조회 실패 시 기존 일정 상태를 유지합니다. 새로고침과 인증 완료 시 이전 요청을 취소하고 새 판정을 확인하며, 늦게 도착한 이력이 이미 제공된 판정을 덮어쓰지 않도록 합니다. 팀 세션 결과 확인 동작은 별도로 유지합니다.
- 커뮤니티 목록은 진입·필터 변경·다음 페이지 조회 때 목록 안에 로딩 표시를 보여 줍니다. 당겨서 새로고침할 때는 기존 목록을 유지하고 상단 로딩 표시만 사용합니다.
- 뒤풀이 참석자·정산 목록·납부 명단은 Repository가 한 페이지와 서버 커서를 반환합니다. 첫 페이지부터 표시하고 목록 끝에서 다음 페이지를 추가합니다. 다음 페이지 실패 시 기존 목록을 보존하고 같은 커서를 재시도하며, 순환 커서는 진행을 멈추고 첫 페이지부터 재시도합니다. 정산 작성 후보는 서버가 커서 없는 단일 응답으로 제공하는 명단을 사용합니다. 후보가 참석자에 한정되지 않으므로 새 정산에는 명시적으로 선택한 대상만 포함하고, 수정에서는 저장된 대상을 복원합니다.
- 내 정산은 뒤풀이 한 페이지씩 요청하고, Domain UseCase가 해당 페이지의 정산·작성자 요약을 조합합니다. 뒤풀이 목록은 `scope=SETTLEMENT`, 각 그룹은 커서 없이 `all=true`로 완전히 조회한 뒤 표시합니다. 전체 조회에 다음 커서가 남으면 일부 금액을 표시하지 않고 조회 실패로 처리합니다. 송금 상세의 전체 미납 합계는 마지막 정산 페이지까지 확인된 경우에만 표시합니다.
- 미납 합계는 Domain에서 미납 상태인 항목만 합산하고, 화면에서 원화 표시 형식을 적용합니다.
- 화면의 날짜·시간 패턴은 `:core:ui`의 `AppDateFormatter`를 재사용합니다. 송금 날짜는 `seoulMonthDayDot`으로 한국 시각의 `MM.dd`를 표시하며 Feature는 송금 상태와 시각 존재 여부를 판단합니다.
- 중요한 처리 결과는 UI 상태로 표현합니다. 화면 이동·Snackbar 같은 일회성 효과와 구분하고 유실 가능한 효과만으로 전달하지 않습니다.
- `BaseViewModel<S, E>`는 상태와 별도로 `Channel.BUFFERED` 기반 `events: Flow<E>`를 제공합니다. 하위 ViewModel은 코루틴에서 `sendEvent`로 효과를 발행하고 Route는 `ObserveAsEvents`로 `STARTED` 이상에서 수집합니다. 이벤트가 없는 ViewModel은 `E`를 `Nothing`으로 지정합니다.
- 뒤풀이 참석 제출과 정산 생성의 완료 안내는 Route에서 일회성 이벤트로 수집하고, 디자인 시스템의 `YappSnackbarHost`에 표시합니다. 스낵바는 일정 시간이 지나거나 확인을 누르면 닫힙니다. 제출된 참석 여부는 상세 상태에 유지합니다.
- 이벤트는 한 Route에서 수집합니다. 수집이 멈춘 동안 버퍼에 남은 이벤트는 다음 수집에서 전달하고, 소비한 이벤트는 재전달하지 않습니다. ViewModel 종료·프로세스 종료나 수신 직후 수집 취소까지 전달을 보장하지 않으므로 복원이 필요한 처리 결과는 상태로 유지합니다.
- 상태 변환 함수는 재실행될 수 있으므로 이벤트를 발행하지 않습니다. 홈 사전 보고 성공은 시트를 닫은 뒤 `ReportCompleted` 이벤트를 발행하고 Route가 기존 완료 토스트를 표시합니다. `isReportComplete`와 소비 확인 콜백은 사용하지 않습니다.
- 게시판 읽음 처리 실패는 공지 ID를 포함한 `ReadFailed` 이벤트로 전달합니다. Route는 현재 공지와 일치할 때 오류 토스트를 표시하며 `hasReadError`를 상태로 보관하지 않습니다.
- 홈·게시판 Route는 `YappToastManager`를 필수 매개변수로 받습니다. App의 상위 Composable이 인스턴스를 생성·유지하고 전달하며 ViewModel에 주입하지 않습니다. Route는 토스트 Host를 연결한 뒤 `ObserveAsEvents`로 효과를 수집합니다.
- 업무 정책은 Domain에서 처리하고 ViewModel은 화면 상태와 요청을 조율합니다.
- 비동기 작업은 Coroutines·Flow를 사용하며 코루틴 취소 예외를 전파합니다.
- 실패 표현과 UI 오류 변환 방식을 일관되게 사용합니다. 프로젝트 오류 타입은 실제 API 계약과 요구사항에 맞춰 정의합니다.

### 홈과 일정 탭의 일정 조회

- Domain의 `YappResult<T, E>`는 성공 값 `Success(value)`와 기능별 실패 사유 `Failure(reason)`를 표현합니다. 코루틴 취소는 호출자에게 전파합니다.
- Data는 이번 주 세션이 없거나 기수 일정 목록이 비어 있는 정상 응답을 성공으로 처리합니다. HTTP 404 응답에 서버 코드 `CURRENT_GENERATION_NOT_FOUND`가 있으면 `ScheduleFailure.NoActiveGeneration`으로, 그 밖의 통신·응답 오류는 `ScheduleFailure.Unavailable`로 변환합니다.
- `SessionScheduleRepository`의 두 조회는 `YappResult<T, ScheduleFailure>`를 반환합니다. 홈과 일정 탭은 이를 받아 빈 일정(`Empty`), 활성 기수 부재(`Inactive`), 조회 실패(`Error`)를 구분해 표시합니다.
- `:core:ui`의 `BaseViewModel`은 읽기 전용 상태를 공개합니다. `launchRequest`는 화면이 전달한 로딩·성공·실패 함수를 최신 상태에 적용합니다. 이 함수들은 여러 번 실행될 수 있으므로 외부 작업 없이 새 상태만 계산합니다. 각 화면은 반환된 `Job`으로 동일한 일정 재요청을 건너뛰고, 홈의 주간 공지는 별도로 갱신합니다.

## Repository와 DataSource

- Repository 계약은 Domain, 구현은 Data에 둡니다. 사용하는 책임을 기준으로 계약을 나누고 관련 없는 기능을 거대한 인터페이스에 모으지 않습니다.
- 원격·로컬 데이터 접근은 DataSource 경계로 분리합니다. 원격 요청의 공통 실패 분류는 `:core:network`의 `invokeRequest`를 사용합니다. 기존 계약이 예외를 던지는 경우 `invokeRequestOrThrow`로 원래 예외를 전파하고, 기능별 상태 코드·본문 해석은 기존 경계에 유지합니다.
- `RepositoryImpl`은 기능별 DataSource 인터페이스를 생성자로 주입받고 구체 구현을 내부에서 만들지 않습니다. DataSource 공통 모델·오류 계약은 Data가 소유하며 공급자별 DTO·SDK 타입은 어댑터 내부로 제한합니다. App이 기능별 인터페이스에 공급자 어댑터를 조립하고 Fake는 테스트에서 사용합니다. 현재 일정·출석 검증·보고는 YAPP 서버 어댑터를 사용하며 적용 상태는 [아키텍처](architecture.md#데이터-공급자-교체-경계)를 따릅니다.
- DTO는 Data 내부에 두고 Domain 변환도 Data에서 처리합니다.
- 직접 소유하는 DTO·Data 모델의 변환은 원본 타입의 `toData()`·`toDomain()` 멤버 함수로 캡슐화합니다. DataSource·Repository 파일에 해당 타입의 매핑 확장 함수를 두지 않습니다. 호출부는 요청·결과 흐름을 조율하며 의존성 방향은 유지합니다.
- Domain에서 UI 모델·리소스로 바꾸는 책임은 Feature에 둡니다. `:core:ui` 모듈의 공통 UI 모델(`AttendanceStatusUiModel`, `HomeAttendanceLocationIssue` 등)로 변환하는 확장 함수 매퍼는 `:core:ui`의 `com.yapp.plus.core.ui.mapper` 패키지로 공통화해 분리합니다. 특정 Feature 전용 UI 모델로 변환하는 매퍼는 해당 Feature의 `model` 패키지에 둡니다. 실제로 여러 Feature가 공유할 때 의존성 방향을 유지하며 공통화합니다.
- UseCase는 정책·Repository 조합·재사용이 필요한 경우에 추가하고 단순 전달용 클래스는 일괄 생성하지 않습니다.

알림 선택은 `NotificationPreferenceRepository` → DataSource → 백업 제외 DataStore로 저장합니다. 세션 저장소와 분리하고 손상된 값은 OFF로 복구합니다. App singleton이 저장소와 Firebase·서버 기기 API를 조립합니다. 설정 ViewModel·Route는 Android 앱 알림 설정을 열고 복귀 시 시스템 권한 상태를 선택에 반영합니다. App의 MainActivity는 홈 탭 진입 때 저장 선택이 ON인 경우 알림 권한을, 정밀 위치 권한이 없는 경우 위치 권한을 순서대로 한 번 요청합니다. App 조율자는 자동 동기화와 기기 등록·해제를 직렬화하며 서버 실패는 설정 화면에 전달하지 않습니다.

## 객체 조립과 화면 이동

- 각 모듈은 자신의 객체 구성 정보를 제공하고 전체 조립은 App에서 담당합니다. Android DI는 Hilt를 사용하며 App이 `@HiltAndroidApp` 진입점을 소유합니다.
- 화면 목적지는 타입으로 표현합니다. 전체 이동은 App에서 조율하고 Feature 경계를 유지합니다.
- 하위 UI 컴포넌트는 콜백으로 이동을 요청하며, 다른 화면의 구현 대신 필요한 식별자와 입력을 전달합니다.
- 시스템 뒤로 가기와 전체 내비게이션은 App이 소유합니다. 공통 레이아웃은 뒤로 버튼의 콜백만 전달하고 `BackHandler`나 목적지 선택을 포함하지 않습니다. 시스템 바 inset도 App에서 공급합니다.

### 시작 시 최소 빌드 확인

- SplashViewModel은 `AppVersionRepository`로 미인증 최소 빌드를 조회한 뒤 세션을 복원합니다. Domain의 `MinimumBuildPolicy`가 설치 빌드와 비교하며 App은 실제 BuildConfig의 versionCode를 Long으로 주입합니다.
- 기준 미만이면 로그인·메인 콜백을 발행하지 않고 업데이트 안내 상태를 유지합니다. 스토어 이동은 App 콜백으로 조립합니다. 조회 실패·잘못된 정책·5초 시간 초과는 정상 진입을 허용하고 외부 취소는 전파합니다.
- API의 Android platform·0 이상 Long 값은 Data에서 검증하고 Repository는 `invokeRequestOrThrow`를 사용합니다. 별도 영구 캐시 없이 다음 시작에서 새 정책을 조회합니다.

### 가입 입력 흐름

- `:feature:signup`은 단일 `SignUpRoute`와 ViewModel로 이름·휴대폰 입력과 내부 뒤로 가기를 소유합니다. Route는 Feature 안에서 `hiltViewModel()`로 ViewModel을 가져옵니다.
- 입력값과 현재 단계는 `SavedStateHandle`로 유지·복원합니다. 이름이 공백이 아니면 휴대폰 입력으로 이동합니다.
- 가입 토큰은 App 메모리에만 유지하고 Navigation·`SavedStateHandle`에 저장하지 않습니다. Signup ViewModel은 입력 검증·요청 중복 방지·실패 재시도와 서버 성공 결과를 관리합니다. 이름·전화번호는 `POST /api/users`에 제출하고 성공 응답의 YAPP 세션을 저장한 뒤 완료 화면에서 메인으로 이동합니다. 저장된 완료 단계는 휴대폰 입력으로 복원합니다.
- Data는 가입 `fieldErrors`를 Domain의 입력별 오류로 변환하고 Feature는 오류가 난 입력창과 안내 문구를 선택합니다. 이름만 오류이면 이름 화면에서 기존 전화번호로 재제출할 수 있는 상태를 `SavedStateHandle`에 보관해 전화번호 단계를 생략합니다. 전화번호를 바꾸면 이 상태를 해제하고, 두 필드가 모두 오류이면 이름 → 전화번호 순서로 수정합니다. 입력 오류는 해당 값을 바꾸면 지우며 요청 중에는 입력 변경·이동·중복 제출을 막습니다.

## Google 크레덴셜과 세션 작업

- `GoogleLoginCredential`은 ID 토큰과 원본 nonce를 전달하며 영구 저장·로그 출력을 금지합니다. Google 요청에는 nonce의 SHA-256 hex를 보내고 App 콜백에는 원본을 전달합니다.
- Credential Manager 요청은 중복 입력·취소·실패·재시도를 처리합니다. App은 `POST /api/auth/oidc/google/native-authentications` 결과에 따라 YAPP 세션을 저장해 메인으로 이동하거나, 일회용 가입 토큰을 메모리에 두고 Signup 목적지로 이동합니다. 서버 응답에 필요한 access/refresh token 쌍이 없으면 로그인 성공으로 처리하지 않습니다.
- `SplashScreen`이 자체 ViewModel의 저장된 로그인 정보 확인 결과를 읽고 메인 또는 로그인 이동 콜백을 호출합니다. `AppNavigationRoute`는 각 콜백을 목적지에 연결합니다. 서버 로그인 교환 실패는 로그인 재시도 오류로 표시합니다.
- 공지와 사전 보고는 ViewModel에서 실제 Repository 요청·재시도·중복 입력을 관리합니다. 공지 상세 조회는 자동으로 읽음 처리하지 않으며 확인 버튼 뒤 서버 성공을 반영합니다. My 본인 프로필은 출석과 별도로 조회·재시도하며 로딩·실패 시 세션 이름을 표시합니다. 지각 면제권·문의·설정 알림은 Figma UI를 유지합니다. 미확인 조회값은 `—`로 표시합니다. 알림 선택은 Domain 계약 → Data → 백업 제외 DataStore에 저장합니다. 설정 Feature는 상태와 콜백을 렌더링하고 App ViewModel·Route가 Android 앱 알림 설정을 엽니다. App의 푸시 조율자는 시스템 권한 상태에 따라 선택을 동기화하고 기기 등록·해제를 백그라운드에서 처리합니다. App의 문의 콜백은 YAPP 카카오톡 채널을 엽니다. 실제 회원 값이나 서버 저장 성공을 임의로 만들지 않습니다. My 점수·출석 이력은 별도 요청 상태와 재시도를 제공합니다.
- 서버 인증 결과를 받은 뒤 `NavController`를 조작하는 구간은 `Dispatchers.Main.immediate`에서 실행합니다. 실제 신규 계정 E2E에서 확인한 메인 스레드 위반 예외를 이 경계에서 방지합니다.
- 설정의 ViewModel은 로그아웃·통합 탈퇴의 진행·오류와 중복·교차 요청을 관리합니다. 성공하면 `SettingsRoute`의 완료 콜백으로 App이 메인 백 스택을 정리하고 로그인 화면으로 전환합니다. 실패하면 오류를 표시하고 다시 요청할 수 있습니다. 코루틴 취소는 전파하고 진행 상태를 해제합니다.
- Data는 로그아웃에 현재 refresh token을 담아 미인증 client로 요청하고, 통합 탈퇴는 access token을 자동 첨부·갱신하는 인증 client로 요청합니다. 두 작업 모두 성공 응답을 받은 뒤 token 쌍을 삭제합니다. 설정은 요청과 그 결과를 처리하고 App은 완료 콜백을 로그인 목적지에 연결합니다. 제품 동작은 [MEM-04](https://github.com/YAPP-admin/yapp-plus-policy/blob/main/members.md)를, API 계약은 서버 사용자 API 문서를 확인합니다.

## My 출석 조회

- My Route는 Feature 내부 Hilt ViewModel의 상태를 생명주기에 맞춰 수집합니다. 별도 출석 내역 화면과 하단 탭 숨김·뒤로 가기 상태는 App이 소유합니다.
- 점수와 이력은 독립적으로 요청·실패·재시도하며 동일 자원의 중복 요청은 합칩니다. 대상자가 아닌 점수 응답은 0점으로 바꾸지 않고 Figma 요약의 조회값을 `—`로 표시합니다.
- 이력은 서버 정렬과 불투명 cursor를 보존하고 목록 끝에서 다음 페이지를 조회합니다. 실패 시 기존 목록·cursor를 유지하고 재시도합니다. 동일 sessionId는 중복 표시하지 않고 순환 cursor는 오류로 처리합니다. 재진입·새로고침은 첫 페이지부터 시작합니다.
- 최종 출석 상태와 TEAM 검토 상태를 구분합니다. 서버의 PRESENT 정정을 과거 검토 결과로 덮어쓰지 않으며, 미확정·검토중을 결석으로 간주하지 않습니다. 점수와 횟수는 서버 값을 그대로 표시합니다.

## HTTP 인증 세션 갱신

이 절은 YAPP API가 발급한 access/refresh token 쌍에 적용합니다.

- API 서버의 인증된 요청이 401을 받으면 refresh token으로 `POST /api/auth/session-renewals`를 호출하고, 성공한 경우 원래 요청을 한 번만 재시도합니다. method·body·query·기존 헤더를 유지하고 Authorization을 새 access token으로 교체합니다. 재시도도 401이면 추가 갱신하지 않습니다.
- 동시에 전송한 요청은 같은 갱신 작업과 결과를 공유합니다. 갱신 완료 뒤 늦게 도착하는 이전 토큰의 401도 그 결과를 사용합니다. 일시적인 실패도 같은 요청 집합에서 공유하고, 이후 새 요청은 다시 갱신을 시도할 수 있습니다.
- access/refresh token은 하나의 불변 토큰 쌍으로 교체합니다. 갱신 API의 401은 해당 토큰 쌍을 제거하고, 네트워크·서버 오류나 올바르지 않은 성공 응답은 기존 세션을 보존하며 호출자에게 실패를 전달합니다.
- 개별 요청의 취소는 호출자에게 전파하되 다른 요청이 기다리는 갱신을 취소하지 않습니다. 로그아웃·새 로그인으로 바뀐 세션을 이전 갱신 결과로 덮어쓰거나 다른 계정의 토큰으로 원래 요청을 재시도하지 않습니다.
- Network가 HTTP 인증과 갱신 조율을, Data가 갱신 API 호출과 내부 DTO를 소유합니다. App은 토큰 저장소와 인증 client를 singleton으로 조립하고, 갱신에는 인증 인터셉터가 없는 별도 client를 사용합니다. 다른 origin에는 토큰을 붙이거나 갱신하지 않습니다.
- YAPP access/refresh token 쌍은 DataStore에 함께 저장합니다. Network의 `TokenPersistence` 계약을 Data의 `SessionTokenLocalDataSource`가 구현하고, 실제 직렬화·암호화·파일 관리는 `:core:datastore`가 담당합니다. App이 저장소와 client를 singleton으로 조립합니다. 첫 인증 요청은 저장된 세션의 비동기 복원을 기다립니다.
- 로그인 결과는 suspend `TokenStore.updateTokens`로 공급합니다. 갱신 결과의 조건부 교체와 세션 삭제는 같은 Mutex로 직렬화하고, 저장이 끝난 뒤 메모리 상태를 갱신합니다. 저장 도중 호출자가 취소돼도 디스크·메모리 반영 구간은 끝까지 완료합니다. 저장 실패는 호출자에게 전파하며 성공으로 처리하지 않습니다.
- `:core:datastore`는 DataStore 1.2.1의 단일 불변 레코드와 `updateData`를 사용합니다. Android Keystore의 AES-256-GCM 키로 암호화하고 `noBackupFilesDir`에 저장합니다. API base URL별 파일을 분리해 개발·운영·모킹 환경의 세션을 섞지 않습니다. 파일 손상·복호화 불가는 빈 세션으로 복구하고 일반 I/O 실패는 전파합니다. 토큰과 직렬화 원문은 로그에 남기지 않습니다.
- 세션 레코드는 토큰 쌍과 함께 선택적 사용자 이름과 로그인별 `storageKey`를 보관할 수 있습니다. 토큰 갱신·프로세스 복원은 이 키와 이름을 유지하고, 새 로그인·로그아웃은 이전 이름을 지웁니다. 이름 갱신은 현재 키가 일치할 때만 허용해 지연된 응답이 다른 계정에 반영되지 않도록 합니다. 인증·가입 응답의 이름 저장과 My 표시를 연결했습니다. 이름 저장에 실패하면 해당 로그인 세션을 정리해 불완전한 성공을 반환하지 않습니다. 이름이 없는 기존 레코드도 복원합니다.
- 저장된 세션이 없으면 인증 토큰을 공급하지 않습니다. `local.properties` access-token 주입 경로는 제거했습니다. Google ID 토큰·nonce와 일회용 가입 토큰은 세션 저장소에 넣지 않습니다. Google 인증·가입의 성공 세션은 suspend `TokenStore.updateTokens`로 공급합니다. 갱신 거절로 현재 토큰을 제거한 뒤 Network가 거절 상태를 발행하고 Data가 Domain 계약으로 전달합니다. `AppNavigationRoute`가 이 신호를 받아 로그인으로 돌아갑니다. 일반 토큰 삭제와 새 로그인은 이 신호를 해제합니다. 토큰 삭제에 실패하거나 거절 응답이 이미 교체된 토큰의 것이면 거절 상태를 발행하지 않습니다.

업무 정책·상태 전이·매핑·오류 처리의 경계 조건을 기존 테스트 도구로 검증합니다. Repository 테스트 대역은 가능한 경우 Fake를 사용합니다. 여러 모듈에서 재사용할 Fake·테스트 도구가 생기면 테스트 의존성으로만 연결합니다. 변경 모듈과 영향받는 호출부부터 검증하고 실제 결과를 기록합니다.

로그인·가입 응답의 이름은 토큰과 같은 암호화 레코드에 저장합니다. 세션별 저장 키를 통해 토큰 갱신에는 이름을 보존하고 다른 계정 로그인·세션 삭제에는 제거합니다. 늦게 도착한 이름 저장은 현재 세션 키와 일치할 때만 적용합니다. 공지 첨부의 서명 URL은 영구 캐시하지 않으며 실패 시 상세를 다시 조회합니다. 팀 사진은 인증 API로 업로드 URL을 발급받은 뒤 인증 헤더가 없는 별도 client로 업로드합니다.

- 게시판 첨부 이미지 뷰어는 선택한 키와 로딩·오류·콘텐츠 상태를 ViewModel에서 관리합니다. 만료되거나 불러오기에 실패한 URL은 공지 상세를 다시 조회해 갱신하고, 닫기·공지 변경 시 진행 중인 조회를 취소합니다. 이미지는 메모리·디스크 캐시에 저장하지 않습니다.


### 소모임 공통 표시 컴포넌트

혼합 목록 조회는 `GatheringListRepository`가 `GatheringListPage`를 반환합니다. `GatheringListItem`의 소모임과 번개를 구분하고 `GatheringListKey(type, id)`를 항목 식별에 사용합니다. 서버의 정렬과 cursor를 보존하며 `FLASH` 필터는 Data에서 `IMPROMPTU`로 변환합니다. [DEC-0138](decisions.md#dec-0138--소모임번개-혼합-목록-조회-계약)

기존 `GatheringRepository.fetchGatherings`와 `GatheringPage`는 소모임 전용 화면의 호환 계약입니다. 번개 항목을 소모임으로 변환하거나 제거하지 않고 실패로 처리합니다. 혼합 목록의 ViewModel·유형별 상세 이동은 후속 작업에서 새 조회 계약으로 전환합니다.

`GatheringMixedListScreen`은 선택 필터와 `GatheringPageState<GatheringListItem>`·콜백을 받는 표시 UI입니다. 전체에서는 유형 배지, 번개 필터에서는 서버 모집 상태 배지를 표시하고 전달받은 순서를 유지합니다. Lazy 목록 키는 유형·ID를 포함한 문자열이며 열기 콜백은 `GatheringListKey`를 전달합니다. 만들기·필터·페이지 조회는 호출자에게 위임합니다. 실패 재시도는 `onRetry`, 새로고침은 `onRefresh`로 구분하며 실패한 요청과 커서를 선택하는 책임은 호출자가 갖습니다. 초기·추가 조회는 목록 내 로딩을, 새로고침은 별도 `isRefreshing` 입력을 사용합니다. [혼합 목록 UI 검증](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-12-31-mixed-gathering-list-ui.md)

`:feature:community:gathering`은 작성자·인증 카드·반응 수와 조회 로딩·실패 피드백을 자체 표시 컴포넌트로 제공합니다. 입력은 Domain 모델과 콜백이며 요청·변경·화면 이동은 포함하지 않습니다. 목록의 이미지 참조는 URL로 추측하지 않고 확인된 사진 수로 표시합니다. 개발 빌드의 화면과 ViewModel은 [PR #394](https://github.com/YAPP-admin/yapp-plus-android/pull/394)에서 연결했습니다.

활동 목록은 서버 순서를 유지하며 앞 글과 주차가 다를 때만 제목을 표시합니다. 글 상세에는 주차 칩을 유지하고 댓글 행에는 경과 시간을 표시합니다. 본인 글의 더보기 메뉴와 삭제 확인창은 기존 `canDelete`와 요청 진행 상태를 따릅니다. [소모임 디자인 QA #395](https://github.com/YAPP-admin/yapp-plus-android/issues/395)

### 번개 상세·생성의 선행 계약

`ImpromptuRepository`는 상세·참여자 명단·대표 사진 조회와 대표 사진 업로드·생성을 `YappResult`로 분리합니다. 상세의 공통 표시값은 기존 `ImpromptuCard`를 재사용하고 방장·본인 여부는 참여자 응답으로 전달합니다. 생성 초안은 한국 시간의 날짜·선택 시간·모집 마감과 업로드 완료 사진 예약을 보유합니다. Data는 사진 예약·서명 헤더 PUT·요청 필드 매핑을 소유하며 업로드를 마친 참조와 `reservationExpiresAt`만 반환합니다. 생성 요청을 전송한 뒤 결과를 확인하지 못하면 `CreationUnconfirmed`로 구분해 자동 재전송하지 않습니다. [DEC-0139](decisions.md#dec-0139--번개-상세생성-domain-계약)

`ImpromptuParticipationRepository`는 참여와 참여 취소를 별도 `YappResult` 작업으로 정의합니다. 승인·권한·없음·중복 참여·모집 마감·방장 취소 금지·취소 경합을 구분합니다. Data는 인증된 본문 없는 POST·DELETE의 204 성공과 HTTP 상태·오류 코드를 이 계약으로 변환하며 취소를 전파하고 자동 재전송하지 않습니다. `ImpromptuCreationRules`는 서버 계약의 생성 입력 범위와 KST·분 단위 시각·미래 마감을 검증하는 순수 Kotlin 규칙입니다. 현재 시각을 인자로 받아 경계 조건을 검증하고 Data는 생성 전 검증과 사진·정원 상한에 사용합니다. Feature의 소비는 후속입니다. [작업 #445](https://github.com/YAPP-admin/yapp-plus-android/issues/445)

Data 구현을 Hilt에 등록했습니다. Repository는 유효한 ID·사진 MIME/크기·예약 만료·분 단위 입력을 검증하고 `YappResult`를 반환합니다. 사진 PUT은 인증·로깅·리디렉션이 없는 전용 client로 실행하며 업로드 완료 뒤에도 예약의 유효성을 확인합니다. API 인증 실패와 PUT 실패를 구분하고, 생성 결과를 확인하지 못한 실패는 `CreationUnconfirmed`로 반환합니다. 혼합 목록의 ViewModel·실제 화면 이동은 후속이며 임시 준비 중 안내를 새 진입점에 추가하지 않습니다.

`:feature:community:impromptu`는 Domain 상세·참여자와 콜백으로 정보·명단·헤더·오픈카톡을 표시합니다. 모집 상태와 초과 인원은 서버 값을 보존하고 날짜·직군 아바타는 Core UI를 재사용합니다. 참여자 기수는 명시적 nullable UI 입력으로 표시하며 현재 API의 기수 필드 보완 후 Feature가 전달합니다. 상세 화면은 고정 헤더·버튼과 스크롤 본문을 조립하고 상세/멤버 조회 상태·재시도 콜백을 분리합니다. 사진은 전달된 URL을 캐시 없이 표시하고 실패 시 슬롯을 유지하며 오류 콜백을 전달합니다. 생성 폼은 원문 입력·로컬 사진 URI·날짜·시간과 편집/제출 가능 상태를 받아 표시하며 변경·선택·삭제·제출을 이벤트로 전달합니다. 입력 검증·사진 선택기·업로드·요청·권한·이동 조율은 후속입니다. [생성 폼 검증](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2027-01-01-impromptu-create.md) [화면 검증](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2027-01-01-impromptu-detail-screen.md)

번개 상세 Feature는 `ImpromptuDetailRoute`의 생명주기에 맞춰 `ImpromptuDetailViewModel`에서 상세와 참여자 명단을 독립 조회합니다. 재시도는 실패한 조회만 실행하고 최초 진입 이후 복귀 시 두 조회를 갱신합니다. 이미지 URL 누락이나 로딩 실패에는 상세 조회 주기마다 한 번만 URL을 다시 요청합니다. 권한 거절·인증 필요·삭제된 항목은 이전 상세와 명단을 지우고 진행 중 조회를 취소합니다. 참여자 기수는 응답에 없으므로 미확인으로 유지합니다. App 탐색은 후속 PR에서 연결합니다. [작업 #445](https://github.com/YAPP-admin/yapp-plus-android/issues/445)

번개 상세의 참여·취소는 서버 모집 상태와 참여자 응답에서 본인·방장을 구분해 액션을 표시하며 확인창에서 승인한 요청만 전송합니다. 요청 중에는 중복 입력과 조회를 막고 오픈카톡 정보를 숨깁니다. 성공·실패·경합 후 상세와 명단을 서버에서 다시 조회하며 실패한 쓰기 요청을 자동 재전송하지 않습니다. 목록 갱신은 App 탐색 연결 단계에서 적용합니다. [작업 #445](https://github.com/YAPP-admin/yapp-plus-android/issues/445)

번개 생성 입력은 `ImpromptuCreateRoute`의 시스템 사진·날짜·시간 선택기와 ViewModel을 연결합니다. 텍스트·날짜·시간·미정 여부는 SavedStateHandle에 보존하되 사진 URI와 바이트는 복원하지 않습니다. JPEG/PNG의 MIME·크기·이미지 헤더를 검증하고 Domain의 입력 규칙으로 준비 상태를 계산하며, 실제 제출과 업로드는 후속 PR에서 연결합니다. [작업 #445](https://github.com/YAPP-admin/yapp-plus-android/issues/445)

### 사전 출결 보고 확인과 수정

ATT-04의 현재 사용자 API 계약을 사용합니다. 기존 보고 조회가 성공하면 제출 유형·사유·서버 제출 시각을 먼저 표시하고, 명시적인 다시 보고하기를 통해 입력 단계로 이동합니다. 조회 실패는 신규 보고로 처리하지 않고 다시 조회할 수 있게 합니다. 유형·사유 입력을 오갈 때는 작성 값을 유지하고 세션 시작 시각을 제출 직전 다시 검사합니다. 수정은 기존 보고 ID로 PUT을 요청합니다. 서버의 결석 감점 기준 및 수신 가능 시간 확정은 앱에서 재계산하지 않습니다.
