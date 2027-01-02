---
authority: canonical
status: active
last_verified: 2026-11-30
---

# 결정 기록

확정된 정책의 변경 이유를 날짜순으로 남깁니다. Android 개발 규칙은 분야별 문서에서, 제품 정책은 [공용 정책 레포](https://github.com/YAPP-admin/yapp-plus-policy)에서 읽습니다. 아래 과거 제품 정책과 당시 문서 링크는 확인 이력이며 현재 기준이 아닙니다(DEC-0132). 새 결정에는 마지막 ID 다음 번호를 부여하고, 이전 결정을 대체하면 해당 ID를 기록합니다. 이전 항목은 삭제하거나 현재 규칙처럼 수정하지 않습니다.

## DEC-0001 · 기존 승인 규칙을 Wiki의 초기 기준으로 이전

- 기록일: 2026-10-04 (기존 결정의 원래 확정일이 아닌 이전 작업일)
- 결정: 승인된 아키텍처, 모듈, 설계 패턴, 코딩 규칙을 분야별 Wiki 문서의 초기 기준으로 삼습니다.
- 이유: 에이전트 작업 지침과 실제 프로젝트 규칙을 분리하고 중복을 줄입니다.
- 근거: [이슈 #3](https://github.com/YAPP-admin/yapp-plus-android/issues/3), [PR #4](https://github.com/YAPP-admin/yapp-plus-android/pull/4), 기존 `AGENTS.md`와 프로젝트 스킬.
- 반영: [아키텍처](architecture.md), [모듈 구조](module-structure.md), [설계 패턴](design-patterns.md), [코딩 컨벤션](coding-conventions.md), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md).
- 대체한 결정: 없음.

## DEC-0002 · 세션 정책 갱신과 지식 후보 승격 절차 도입

- 기록일: 2026-10-04
- 결정: 명확히 확정된 정책은 해당 Wiki와 이 기록에 같은 작업에서 반영합니다. 근거가 부족한 반복 지식은 inbox 후보로 보관하고 사용 근거를 검토한 뒤 승격합니다.
- 이유: 세션에서 생긴 장기 지식의 누락을 줄이고 후보를 공식 정책으로 오인하지 않도록 합니다.
- 근거: 이번 세션의 사용자 요청, [이슈 #5](https://github.com/YAPP-admin/yapp-plus-android/issues/5), [참고 저장소의 Wiki 유지보수 흐름](https://github.com/chanho0908/Keepiluv-Agent/blob/3e570985bf6561e59f419380f4d4ea8514c24ee7/wiki/schema/maintenance.md).
- 반영: [Wiki 운영](README.md), [후보함](inbox/README.md), `AGENTS.md`.
- 대체한 결정: 없음.

## DEC-0003 · Figma 타이포그래피를 앱 디자인시스템의 기준으로 적용

- 기록일: 2026-10-05
- 결정: YAPP Figma Typography 페이지의 25개 텍스트 스타일, Pretendard JP 글꼴과 `"ss10" 1` 글꼴 기능을 `:core:designsystem`의 기준으로 적용합니다. Material 3 타이포그래피 슬롯은 이 토큰으로 연결합니다.
- 이유: 화면에서 반복 가능한 글자 스타일을 앱 코드에서 공유하고, 디자인과 구현의 수치를 일치시킵니다.
- 근거: [이슈 #9](https://github.com/YAPP-admin/yapp-plus-android/issues/9), [YAPP Figma Typography](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3-50739), 사용자 확인.
- 반영: [디자인시스템](design-system.md), `:core:designsystem`의 `YappTypography`와 `YappTheme`.
- 대체한 결정: 없음.

## DEC-0004 · 공통 컴포넌트 색상 토큰 중앙화

- 기록일: 2026-10-06
- 결정: 공통 디자인시스템 컴포넌트의 고정 색상은 `:core:designsystem/theme/Color.kt`의 `YappColor` 토큰으로 관리하고 컴포넌트와 Preview에서 재사용합니다. 기존 ARGB·알파값은 유지합니다.
- 이유: 동일 색상의 컴포넌트별 중복 선언을 없애고 디자인 변경을 한 곳에서 반영합니다.
- 근거: 이번 세션의 사용자 요청, [이슈 #13](https://github.com/YAPP-admin/yapp-plus-android/issues/13)의 Figma Components 구현 범위.
- 반영: [디자인시스템](design-system.md), `:core:designsystem`의 `theme/Color.kt`, PR #14·#16·#18·#19.
- 대체한 결정: 없음.

## DEC-0005 · Gradle convention plugin, Hilt와 Ktor 구성

- 기록일: 2026-10-06
- 결정: 공통 빌드 설정은 `build-logic` included build의 convention plugin으로 관리합니다. Android DI는 Hilt, HTTP client는 Ktor Android engine을 사용하고 JSON 직렬화는 Kotlin serialization을 사용합니다. Hilt 컴파일은 KSP로 처리합니다.
- 이유: 모듈마다 중복된 SDK·JVM·Compose 설정을 한 곳에서 유지하고, 사용자 요청에 따라 앱 DI와 네트워크 기술을 확정합니다. 프로젝트 Kotlin 2.2.10과 호환되는 Ktor 3.3.3 및 kotlinx.serialization 1.9.0을 선택합니다. Ktor 3.3.3의 version catalog는 Kotlin 2.2.21, serialization 1.9.0은 Kotlin 2.2.0을 기준으로 합니다.
- 근거: 사용자 요청, [이슈 #20](https://github.com/YAPP-admin/yapp-plus-android/issues/20), [Gradle convention plugin 안내](https://docs.gradle.org/current/userguide/best_practices_structuring_builds.html), [Ktor 3.3.3 버전 카탈로그](https://github.com/ktorio/ktor/blob/3.3.3/gradle/libs.versions.toml), [Kotlin serialization 1.9.0 릴리스](https://github.com/Kotlin/kotlinx.serialization/releases/tag/v1.9.0), [Hilt 공식 설정](https://developer.android.com/training/dependency-injection/hilt-android), [Dagger 2.60.1 릴리스](https://github.com/google/dagger/releases/tag/dagger-2.60.1).
- 반영: [아키텍처](architecture.md), [모듈 구조](module-structure.md), `AGENTS.md`, `README.md`, `settings.gradle.kts`, `build-logic/`, `gradle/libs.versions.toml`.
- 적용 상태: Convention plugin과 App Hilt 진입점, Ktor 공통 HttpClient·Kotlin serialization 및 debug 개발 토큰 공급을 구현했습니다. API별 호출, DTO와 Repository 구현은 서버 계약이 없어 후속입니다. AGP 9의 내장 Kotlin에서 KSP가 generated source를 등록하도록 `android.disallowKotlinSourceSets=false`를 설정했습니다 ([KSP #2729](https://github.com/google/ksp/issues/2729)).
- 대체한 결정: 없음.

## DEC-0006 · ktlint와 Android CI 검사 도입

- 기록일: 2026-10-06
- 결정: Kotlin과 Gradle Kotlin DSL 서식 검사에는 ktlint Gradle plugin 14.2.0을 사용하고 PR CI에서 `./gradlew ktlintCheck`, `./gradlew test`, `./gradlew :app:assembleDebug :app:bundleRelease`를 실행합니다.
- 이유: CI에서 코드 서식, 기존 Android·Domain 단위 테스트, 앱 Debug APK와 Release bundle을 함께 검증합니다. 저장소의 앱 모듈은 `:app`이며 `testAndroidHostTest` 태스크는 없습니다. `./gradlew test`가 현재 모듈들의 단위 테스트 태스크를 실행합니다.
- 근거: 사용자 요청, [이슈 #22](https://github.com/YAPP-admin/yapp-plus-android/issues/22), [ktlint Gradle plugin 14.2.0](https://plugins.gradle.org/plugin/org.jlleitschuh.gradle.ktlint/14.2.0).
- 반영: [코딩 컨벤션](coding-conventions.md), `gradle/libs.versions.toml`, `build.gradle.kts`, `.github/workflows/android-ci.yml`.
- 적용 상태: `:app`과 `:core:designsystem`의 적용 전 위반을 각 `ktlint-baseline.xml`에 기록했습니다. `ktlintCheck`는 기준 파일에 없는 신규 위반을 계속 검사합니다.
- 대체한 결정: 없음.

## DEC-0007 · opt-in Astra 계획·6.1 SOL 구현 흐름

- 기록일: 2026-10-07
- 결정: 사용자가 `/yapp-work`를 호출한 경우에만 `gpt-6-astra` 서브에이전트가 읽기 전용 계획을 작성합니다. 사용자의 명시적 승인 뒤 `gpt-6.1-sol` 서브에이전트가 승인된 계획을 구현합니다. 두 단계는 추론 수준 `max`로 직렬 실행하며, 기본 모델과 다른 작업의 흐름은 변경하지 않습니다.
- 이유: 계획 검토와 구현을 모델 역할별로 분리하면서, 승인 전에 저장소나 GitHub 상태가 바뀌지 않도록 합니다.
- 근거: 사용자 요청 및 승인, [이슈 #24](https://github.com/YAPP-admin/yapp-plus-android/issues/24).
- 반영: `AGENTS.md`, `.codex/prompts/yapp-work.md`.
- 대체한 결정: 없음.

## DEC-0008 · 로그인·회원가입용 공용 UI 변형

- 기록일: 2026-10-07
- 결정: 승인된 Figma의 로그인·회원가입 표현을 버튼·입력창·팝업의 명시적 변형과 별도 색상 토큰으로 제공합니다. 기존 공용 기본값을 유지하며 화면 상태·검증·인증 연동과 로고 리소스는 Feature가 소유합니다.
- 이유: 기존 공용 표현과 다른 색상·크기·정렬을 보존하면서 후속 인증 화면에서 같은 UI 계약을 재사용합니다.
- 근거: UI만 구현하고 카카오 제공자를 사용하는 사용자 승인, [이슈 #26](https://github.com/YAPP-admin/yapp-plus-android/issues/26), [Figma 로그인·회원가입](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487).
- 반영: [디자인시스템](design-system.md), [공통 컴포넌트](design-system-components.md), `:core:designsystem`.
- 적용 상태: 공용 UI 변형을 추가했습니다. 화면과 앱 진입점 연결은 [이슈 #27](https://github.com/YAPP-admin/yapp-plus-android/issues/27)에서 진행합니다.
- 대체한 결정: 없음.

## DEC-0009 · 인증 공통 표현과 독립 Preview 기반

- 기록일: 2026-10-07
- 결정: 인증의 재사용 가능한 표현을 Designsystem에서 제공하고 시스템 뒤로 가기·전체 화면 이동은 App이 소유합니다. 범용 Preview provider·입력 fixture는 독립된 `:core:preview`의 debug 소스에 두며 소비 모듈도 debug 의존성으로만 연결합니다. 새로 만들거나 이동·수정하는 모든 UI 컴포넌트에는 개별 Preview를 제공하고, 코드에 드러난 내용을 반복하는 불필요한 주석·KDoc을 추가하지 않습니다. PR에 첨부하는 스크린샷은 `<img src="..." width="300" />`으로 표시합니다.
- 이유: 후속 로그인·회원가입 모듈에서 공통 표현과 Preview 데이터를 재사용하면서 기능 상태·목적지·업무 정책의 경계를 유지합니다.
- 근거: 이번 세션의 사용자 승인, [이슈 #33](https://github.com/YAPP-admin/yapp-plus-android/issues/33), 후속 화면 작업 [이슈 #27](https://github.com/YAPP-admin/yapp-plus-android/issues/27).
- 반영: [코딩 컨벤션](coding-conventions.md), [모듈 구조](module-structure.md), [설계 패턴](design-patterns.md), [공통 컴포넌트](design-system-components.md), `README.md`, `.codex/prompts/yapp-work.md`, `.codex/prompts/yapp-pr.md`.
- 적용 상태: 공통 표현 5개와 각각의 Preview, 범용 Preview 지원 모듈을 제공합니다. 로그인·회원가입 모듈 분리와 화면 연결은 기반 PR 병합 뒤 후속 작업에서 구현합니다. Hilt 객체 조립 문구는 DEC-0005의 확정 내용과 실제 코드에 맞춰 동기화했습니다.
- 대체한 결정: 없음. DEC-0008의 기능 상태·검증·인증 연동·카카오 로고의 Feature 소유는 유지합니다.

## DEC-0010 · 로그인 시작점과 회원가입 진입 요소 제거

- 기록일: 2026-10-07
- 결정: 앱 초기 화면은 카카오 로그인 UI로 제공합니다. 회원가입 안내 문구·버튼과 “또는” 구분선은 표시하지 않습니다.
- 이유: 사용자가 로그인 화면의 회원가입 진입 요소와 구분선을 제거하도록 확정했습니다.
- 근거: 사용자 명시 요청 및 승인, [이슈 #27](https://github.com/YAPP-admin/yapp-plus-android/issues/27), [Figma 로그인·회원가입](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), `:feature:login`과 앱 초기 화면.
- 적용 상태: 로그인·가입 UI를 별도 모듈로 제공하고 앱은 로그인 화면으로 시작합니다.
- 대체한 결정: 없음.

## DEC-0011 · Navigation 2 기반 가입 UI 데모 경로 승인

- 기록일: 2026-10-07
- 결정: 카카오 버튼 → 이름 입력 → 휴대폰 번호 입력 → 운영진 승인 대기의 UI 데모 경로를 Navigation 2로 연결합니다. 실제 인증·가입 서버 처리는 포함하지 않습니다.
- 이유: 화면 표현을 독립 모듈로 분리한 뒤 App에서 승인된 데모 흐름을 연결하기 위해 단계별 PR로 진행합니다.
- 근거: 이번 세션의 사용자 승인, [이슈 #27](https://github.com/YAPP-admin/yapp-plus-android/issues/27).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), `README.md`.
- 적용 상태: 모듈 분리 PR #29 병합 후 [이슈 #35](https://github.com/YAPP-admin/yapp-plus-android/issues/35)에서 Navigation Compose 2.10.2의 타입 기반 목적지와 App의 공통 ViewModel·`SavedStateHandle`로 데모 흐름을 구현했습니다. 뒤로 가기·반복 탭·입력값 유지·복원을 연결하고 입력 검증 없이 다음 버튼을 활성화합니다. 현재 개발 버전의 입력·인증 연결 범위는 DEC-0037을 따릅니다.
- 대체한 결정: 현재 개발 버전의 인증 연결 범위는 DEC-0037에서 정합니다.

## DEC-0012 · 승인 대기 화면에서 메인 탭 UI 데모로 진입

- 기록일: 2026-10-08
- 결정: 승인 대기 화면의 “앱 둘러보기” 동작으로 홈·일정·게시판·My 탭을 가진 정적 UI 데모에 진입합니다. 실제 기기 스크린샷을 위한 임시 홈 시작 경로는 debug 변형에만 추가하고 release의 기존 로그인 진입 흐름을 유지합니다. 탭 화면의 회원·일정·출석 표시는 실제 사용자 데이터나 서버 확정 결과가 아닙니다.
- 이유: 인증 서버가 없는 상태에서 승인 대기 이후의 메인 화면과 하단 탭을 확인할 수 있도록 합니다.
- 근거: 사용자 요청 및 [이슈 #37](https://github.com/YAPP-admin/yapp-plus-android/issues/37), [Figma 아이콘 모음](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3-57816).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), `README.md`, `:feature:attendance`, `:app`.
- 적용 상태: 정적 탭 화면과 공통 하단 내비게이션, 탭 선택·복원, 승인 대기에서 App의 타입 기반 메인 목적지로 이동하는 흐름을 [PR #42](https://github.com/YAPP-admin/yapp-plus-android/pull/42)까지 구현했습니다. 초안의 고유 표현인 홈의 데모 출석 이력과 홈·일정·My의 데모 데이터 안내도 연결했습니다. debug는 홈 탭으로 시작하고 release는 카카오 로그인으로 시작합니다. 실제 기기 캡처는 후속 작업입니다. 실제 인증·출석 API와 정책은 포함하지 않습니다.
- 대체한 결정: 없음.

## DEC-0013 · 승인 대기 화면의 메인 데모 진입 버튼 제거

- 기록일: 2026-10-12
- 결정: 승인 대기 화면의 “앱 둘러보기” 버튼을 제거하고 가입 UI 데모는 승인 대기에서 끝납니다. 메인 탭 확인을 위한 debug 홈 시작 경로는 유지합니다.
- 이유: 사용자 요청에 따라 승인 대기 화면의 하단 액션을 제거해 현재 Figma 표현과 맞춥니다.
- 근거: 이번 세션의 사용자 명시 요청, [이슈 #44](https://github.com/YAPP-admin/yapp-plus-android/issues/44), [Figma 승인 대기](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=222-40229).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), `README.md`, `:feature:signup`, `:app`.
- 적용 상태: 승인 대기 액션·문자열과 App의 메인 이동 콜백을 제거하고 가입 흐름·입력 복원 기기 테스트를 갱신했습니다. 완료·문제 상태의 액션은 제공합니다.
- 대체한 결정: DEC-0012의 승인 대기에서 메인 탭으로 진입하는 결정. 정적 탭 데모와 debug 홈 시작 경로는 유지합니다. 현재 개발 버전의 가입 연결 상태는 DEC-0037을 따릅니다.

## DEC-0014 · 2026 Notion 기반 회원·출석 정책을 Wiki에 반영

- 기록일: 2026-10-18
- 결정: 정관·운영세칙 ver 6.0 (2026)을 기준으로 한 회원 구분, 앱 권한 역할과의 차이, 기수·직군 용어, 출석 점수·상태와 확인된 화면 정책을 Wiki의 기준으로 기록합니다. 출처가 확인 필요·미정·개선안으로 표시한 내용은 미확정으로 유지합니다.
- 이유: 기존 제품 정책은 출석 판정 기준을 미확정으로 두었지만, 최신 문서에서 점수·상태와 화면 동작의 기준 및 근거가 확인되었습니다. 동시에 경계값·일부 대상 자격과 화면 제안은 출처에서 미결정으로 표시하므로 확정 규칙과 분리합니다.
- 근거: [화면 및 기능별 정책 2026](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84800f9abfef181b090892), [용어 정의서 2026](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84802e8e37d0e9ffee3fb9). 두 문서는 YAPP 정관·운영세칙 ver 6.0 (2026)을 출처로 명시합니다.
- 반영: [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [Wiki 목차](README.md).
- 적용 상태: 앱 화면은 기존 UI 데모 상태입니다. 출석·회원 자격 판정이나 인증·가입 API는 연결하지 않았으며, 출석 경계와 서버 계약을 제품 정책의 미확정 항목으로 유지합니다.
- 대체한 결정: 없음.

## DEC-0015 · 메인 하단 탭을 독립 Feature 모듈로 분리

- 기록일: 2026-10-18
- 결정: BottomNavigation의 홈·일정·게시판·My 탭을 각각 `:feature:home`, `:feature:schedule`, `:feature:board`, `:feature:my` 모듈로 분리합니다. App은 네 Feature를 조립하고 메인 내비게이션과 탭 선택 상태를 소유하며, 공통 하단 탭 시각 컴포넌트는 `:core:designsystem`에 둡니다. Feature끼리 직접 의존하지 않습니다.
- 이유: 메인 화면의 네 기능을 독립된 Feature 경계로 관리하면서 기존 App 중심 화면 이동과 공통 디자인시스템 책임을 유지합니다.
- 근거: 사용자 명시 결정, [이슈 #62](https://github.com/YAPP-admin/yapp-plus-android/issues/62). App의 전체 내비게이션 소유와 Feature 간 비의존 원칙은 기존 [아키텍처](architecture.md)를 적용했습니다.
- 반영: [아키텍처](architecture.md), [모듈 구조](module-structure.md), [디자인시스템](design-system.md), `AGENTS.md`, `README.md`, App 및 Feature 모듈.
- 적용 상태: 탭 내비게이션과 선택 상태는 App으로 이동했습니다. 화면 분리 경로는 DEC-0016에서 `:feature:main` 아래로 재정의했으며, 네 탭을 독립 모듈로 옮기고 기존 `:feature:attendance`를 제거했습니다.
- 대체한 결정: 없음.

## DEC-0016 · 메인 탭 Feature 모듈 경로를 `feature:main` 아래로 구성

- 기록일: 2026-10-18
- 결정: 홈·일정·게시판·My를 각각 `:feature:main:home`, `:feature:main:schedule`, `:feature:main:board`, `:feature:main:my`로 둡니다. App은 메인 내비게이션과 선택 상태를 소유하고 네 모듈을 조립합니다. Feature 간 직접 의존성은 두지 않으며 공통 메인 헤더는 `:core:designsystem`에서 제공합니다.
- 이유: 네 탭의 독립 Feature 경계를 `:feature:main` 아래에 모아 표현하고 공통 UI와 App 조립 책임을 명확히 합니다.
- 근거: 사용자의 명시 요청, [이슈 #62](https://github.com/YAPP-admin/yapp-plus-android/issues/62), App으로 탭 셸을 이동한 [PR #64](https://github.com/YAPP-admin/yapp-plus-android/pull/64).
- 반영: [아키텍처](architecture.md), [모듈 구조](module-structure.md), `AGENTS.md`, `README.md`, `:feature:main:board`, `:core:designsystem`.
- 적용 상태: 게시판 화면과 분류 상태를 `:feature:main:board`에, My 화면과 컴포넌트를 `:feature:main:my`에, 일정 화면·상태·모델·리소스를 `:feature:main:schedule`에, 홈 화면·상태·모델·컴포넌트·리소스를 `:feature:main:home`에 분리했습니다. App이 네 화면과 탭 선택을 조립하고 기존 `:feature:attendance`는 제거했습니다. 공통 헤더·데모 안내·아이콘 라벨은 `YappMainHeader`, `YappDemoDataLabel`, `YappIconLabel`로 Designsystem에 둡니다.
- 대체한 결정: DEC-0015의 개별 탭 모듈 경로만 대체합니다. App 소유의 메인 내비게이션과 선택 상태, 공통 하단 탭 표현, Feature 간 비의존 원칙은 유지합니다.

## DEC-0017 · Google 로그인으로 ID 토큰 발급

- 기록일: 2026-10-19
- 결정: 로그인 화면에는 Google 로그인 버튼만 표시합니다. 버튼은 Credential Manager로 Google ID 토큰과 임의 nonce를 받아 메모리 콜백으로 App에 전달합니다. 서버 검증과 YAPP 세션 발급 계약이 없으므로 ID 토큰을 발급해도 로그인 완료나 가입 데모 진입으로 처리하지 않습니다. 로그·영구 저장은 하지 않습니다.
- 이유: 사용자가 카카오 버튼을 Google 로그인으로 교체한 뒤 Cloud OAuth 클라이언트 설정과 Android ID 토큰 발급까지 요청했고, 서버 연결은 ID 토큰 발급까지만으로 범위를 확정했습니다.
- 근거: 사용자 요청 및 범위 확인, [이슈 #79](https://github.com/YAPP-admin/yapp-plus-android/issues/79), [Figma 로그인](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487), Google Cloud `yapp-plus` 프로젝트 External/Testing 설정.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), `README.md`, `:feature:login`, App 인증 콜백.
- 적용 상태: `com.yapp.plus`와 debug SHA-1 Android OAuth 클라이언트, ID 토큰 audience Web OAuth 클라이언트를 구성했습니다. 현재 release 서명 지문은 없어 등록하지 않았습니다. 앱은 기본 Google 프로필 범위의 ID 토큰과 nonce를 획득하지만 서버 검증·YAPP 세션 발급은 미구현입니다. Testing 상태이므로 등록된 테스트 사용자만 로그인할 수 있습니다.
- 대체한 결정: DEC-0010의 로그인 제공자와 DEC-0011의 데모 진입 제공자만 대체합니다. 가입 UI 요소 제거와 가입 화면의 표시·입력 상태는 유지하되 Google ID 토큰만으로 진입하지 않습니다.

## DEC-0018 · 커밋과 PR 작업은 명시 요청이 있을 때만 수행

- 기록일: 2026-10-19
- 결정: 구현 요청은 필요한 이슈 작성, 구현, 검증과 리뷰까지 진행합니다. 커밋과 PR 생성·갱신은 사용자가 해당 작업을 명시적으로 요청한 경우에만 수행합니다. 푸시는 PR 생성·갱신에 필요한 경우에만 합니다.
- 이유: 구현 완료를 커밋이나 PR로 공유하라는 요청으로 간주하지 않도록 합니다.
- 근거: 사용자의 명시 요청, [이슈 #88](https://github.com/YAPP-admin/yapp-plus-android/issues/88).
- 반영: `AGENTS.md`, `.codex/prompts/yapp-work.md`.
- 적용 상태: 두 작업 지침의 실행 범위, 조율자 책임과 완료 절차에 반영했습니다.
- 대체한 결정: 없음. 기존 에이전트 작업 지침을 변경합니다.

## DEC-0019 · 401 세션 갱신과 동시 갱신 중복 방지

- 기록일: 2026-10-19
- 결정: 인증된 API 요청의 401은 refresh token으로 갱신하고 원래 요청을 한 번 재시도합니다. 동시에 전송된 요청은 갱신의 성공·실패를 공유해 refresh token 회전 API의 중복 호출을 막습니다.
- 이유: 여러 화면의 API가 같은 만료 토큰으로 요청해도 동일한 refresh token을 반복 사용하지 않도록 합니다.
- 근거: 이번 세션의 사용자 명시 요청, [이슈 #76](https://github.com/YAPP-admin/yapp-plus-android/issues/76), 개발 서버 OpenAPI의 `POST /api/auth/session-renewals` 계약.
- 반영: [설계 패턴](design-patterns.md), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), `README.md`, Network·Data 및 App 조립.
- 적용 상태: Network의 세션별 갱신 공유와 401 재시도 기반을 구현했습니다. Data 갱신 API 연결과 App DI는 후속 PR입니다.
- 대체한 결정: 없음.

## DEC-0020 · 홈 화면 정적 출석 이력 데모 제거

- 기록일: 2026-10-19
- 결정: 홈 화면에 고정된 최근 출석 이력, 데모 배지와 데모 데이터 안내를 표시하지 않습니다. 출석 기록 API가 연동되기 전까지 홈은 이번 주 세션 조회 API의 상태만 표시합니다. 세션의 예시 값은 debug 전용 Preview에서만 사용합니다.
- 이유: 홈의 데모 코드를 제거해 실제 출석 기록이 없는 상태에서 정적 이력이 사용자 화면에 나타나지 않게 합니다.
- 근거: 이번 세션의 사용자 명시 요청과 현재 홈의 API 연결 상태.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), `README.md`, `:feature:main:home`.
- 적용 상태: 정적 이력 카드와 데모 안내를 제거하고, 무상태 화면의 데모 세션 대체값과 Preview 전용 값을 분리했습니다.
- 대체한 결정: DEC-0012의 홈 데모 출석 이력·안내 부분만 대체합니다. debug 홈 시작 경로와 다른 화면의 데모 UI는 유지합니다.

## DEC-0021 · 의존성 주입과 UI 컴포넌트 패키지 분리

- 기록일: 2026-10-19
- 결정: Android 모듈의 Hilt 의존성 주입 선언은 모듈 루트의 `di/` 패키지에 둡니다. 독립 UI 컴포넌트는 `components/` 패키지에 두고 Route·Screen과 분리합니다. 새 컴포넌트 Preview도 `src/debug`에서 같은 `components/` 패키지 경로를 사용합니다.
- 이유: 의존성 조립과 UI 컴포넌트의 위치를 모듈마다 일관되게 찾아 관리합니다.
- 근거: 사용자의 명시 요청.
- 반영: [모듈 구조](module-structure.md), [디자인시스템 공통 컴포넌트](design-system-components.md).
- 적용 상태: Designsystem과 메인 Feature의 기존 컴포넌트 패키지 및 debug Preview를 `components/`로 옮기고 참조를 갱신했습니다. 로그인 오류 다이얼로그도 Feature의 `components/`로 분리했습니다. 기존 Hilt 의존성 주입 파일은 이미 `di/`에 있어 그대로 유지합니다.
- 대체한 결정: 없음.

## DEC-0022 · 함수는 단일 책임을 갖도록 분리

- 기록일: 2026-10-19
- 결정: 함수는 단일 책임 원칙을 따릅니다. 요청 구성, 외부 호출, 응답 검증·변환처럼 변경 이유가 다른 작업을 책임별 함수로 분리하고, 상위 함수는 흐름을 조립합니다.
- 이유: 함수가 변경되는 이유와 실패 지점을 좁혀 구현·리뷰·검증을 쉽게 합니다.
- 근거: 사용자의 명시 요청과 `getGoogleLoginCredential`의 책임 혼합 지적.
- 반영: [코딩 컨벤션](coding-conventions.md), `:feature:login`의 Google Credential Manager 구현.
- 적용 상태: `getGoogleLoginCredential`은 nonce와 로그인 결과를 조립하고, Credential Manager 요청 구성·실행, credential 검증과 ID 토큰 파싱은 각각 별도 함수가 담당합니다.
- 대체한 결정: 없음.

## DEC-0023 · 수정된 홈 디자인과 출석·출결 보고 흐름

- 기록일: 2026-10-19
- 결정: 수정된 Figma 홈 메인과 알림·출석 입력/완료·사전 보고 화면을 반영하고, 확인된 출석 인증·보고 API를 연결합니다. 서버 성공 뒤에만 완료 UI를 표시하며 조회 계약이 없는 공지·알림 예시는 debug Preview에만 둡니다.
- 이유: 홈에서 이어지는 전체 화면을 반영하라는 사용자 요청과 실제 API의 상태·일회성 변경 결과를 일치시키기 위함입니다.
- 근거: 사용자 확정, [Figma 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=222-40284), [이슈 #82](https://github.com/YAPP-admin/yapp-plus-android/issues/82), 개발 서버 OpenAPI와 backend dev의 출석 검증·보고 계약.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [모듈 구조](module-structure.md), [공통 컴포넌트](design-system-components.md), [디자인시스템](design-system.md).
- 적용 상태: 홈·연결 화면 UI와 API 호출·입력·제출 상태를 구현합니다. 지각은 사용자 지시에 따라 1시간/3시간 선택 단계를 우선 적용하며 디자이너 확인 뒤 조정합니다. 알림·공지·출석 기록 조회와 프로세스 종료 뒤 완료 상태 복원은 후속입니다.
- 대체한 결정: DEC-0020의 출석 이력 데모 제거를 유지하면서 홈 레이아웃과 연결 흐름만 확장합니다. 출석 판정·점수 정책을 새로 확정하지 않습니다.

## DEC-0024 · DataStore 기반 YAPP 세션 저장과 복원

- 기록일: 2026-10-20
- 결정: 서버가 발급·회전한 YAPP access/refresh token 쌍을 DataStore에 함께 저장·복원하고 교체·삭제도 저장에 반영합니다. Google ID 토큰과 nonce는 저장하지 않습니다.
- 이유: 앱 프로세스 재시작 후 최신 토큰 쌍을 복원하고 일회용 refresh token의 회전 결과가 메모리와 디스크에서 일치하도록 합니다.
- 근거: 사용자 명시 요청 “DataStore쓰자” 및 자동 검증 요청, [이슈 #83](https://github.com/YAPP-admin/yapp-plus-android/issues/83).
- 반영: [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), `:core:datastore`, Data 로컬 DataSource, Network 저장 계약, `README.md`, `AGENTS.md`.
- 적용 상태: DataStore 1.2.1·Keystore AES-256-GCM·백업 제외 경로와 namespace별 파일 분리를 구현합니다. 저장·복원 기반 및 재시작 검증을 먼저 반영하며, App DI와 401 갱신·재시도 연결은 후속입니다.
- 대체한 결정: 없음.

## DEC-0025 · 저장된 YAPP 세션과 401 갱신 연결

- 기록일: 2026-10-20
- 결정: App은 DataStore 기반 토큰 저장소와 Network 세션 조율자를 singleton으로 연결합니다. Data는 인증되지 않은 HTTP client로 `POST /api/auth/session-renewals`를 호출해 회전된 access/refresh token 쌍을 반환합니다. 인증된 API의 401은 갱신 결과를 동시 요청과 공유하고 원래 요청을 한 번 재시도합니다.
- 이유: 저장·복원된 세션이 실제 API 요청의 만료 처리와 연결돼야 프로세스 재시작 뒤에도 회전형 refresh token을 사용할 수 있습니다.
- 근거: 사용자 요청과 [이슈 #76](https://github.com/YAPP-admin/yapp-plus-android/issues/76), DataStore 도입 [이슈 #83](https://github.com/YAPP-admin/yapp-plus-android/issues/83), 서버 OpenAPI의 갱신 계약.
- 반영: `:data`, `:core:network`, `:app`, [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), `README.md`, `AGENTS.md`.
- 적용 상태: DataStore 토큰 복원, 갱신 API 호출, App singleton 조립과 401 재시도를 연결했습니다. 초기 Google ID 토큰 검증·YAPP 세션 발급은 후속입니다.
- 대체한 결정: DEC-0019의 Data API·App 조립 후속 부분과 DEC-0024의 App DI·401 연결 후속 부분만 완료합니다. 기존 갱신·동시 요청 공유 정책과 토큰 저장 정책은 유지합니다.

## DEC-0030 · 단일 값을 value class로 표현

- 기록일: 2026-10-21
- 결정: 이름·전화번호처럼 하나의 값을 별도 타입으로 표현할 때 Kotlin `@JvmInline value class`를 사용합니다. 값 자체에 속하는 규칙도 해당 타입이 소유합니다. 여러 값이나 상태를 함께 표현하는 객체에는 일반 `class` 또는 `data class`를 사용하며 모든 원시 값에 래퍼를 일괄 적용하지 않습니다.
- 이유: 하나의 의미를 나타내는 타입이 자체 값을 소유하도록 하여 호출부에서 서로 다른 원시 값을 혼용하는 일을 줄이고 단일 책임을 유지합니다.
- 근거: 사용자 명시 요청 및 [이슈 #102](https://github.com/YAPP-admin/yapp-plus-android/issues/102).
- 반영: [코딩 컨벤션](coding-conventions.md), `:domain:signup`의 `Name`·`PhoneNumber`.
- 적용 상태: `Name`과 `PhoneNumber`를 각각 `@JvmInline value class`로 구현하고, 비어 있지 않은 값인지 판단하는 규칙을 각 타입에 둡니다.
- 대체한 결정: 없음.

## DEC-0031 · Signup Feature가 가입 흐름 전체를 소유

- 기록일: 2026-10-21
- 결정: 이름 입력·휴대폰 입력·임시 가입 완료는 `:feature:signup`의 단일 `SignUpRoute`와 ViewModel이 한 화면 흐름으로 관리합니다. 현재 단계와 입력값은 Feature가 소유하고, App Navigation은 가입 목적지 하나와 완료 콜백만 연결합니다. AppNavHost는 Signup ViewModel을 가져오거나 Feature Route에 전달하지 않습니다.
- 이유: 연속된 가입 단계의 상태·검증·내부 이동 책임을 하나의 Feature에 두고, App이 화면별 ViewModel 조립에 관여하지 않도록 합니다.
- 근거: 사용자의 명시 요청 및 [이슈 #102](https://github.com/YAPP-admin/yapp-plus-android/issues/102).
- 반영: [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), `README.md`, `:feature:signup`, App Navigation.
- 적용 상태: `SignUpRoute`가 Feature 내부에서 `SignUpViewModel`을 가져오며 Name → Phone → Complete 전환과 단계 내부 뒤로 가기를 처리합니다. `AppNavigationDestination.SignUp` 하나를 등록하고 ViewModel 주입을 제거했습니다. `SavedStateHandle`은 입력값과 현재 단계를 보존합니다.
- 대체한 결정: App Navigation이 Signup ViewModel을 전달하던 구현 방식을 대체합니다. 개발 버전의 실제 서버 제출·완료 연결 상태는 DEC-0037을 따릅니다.

## DEC-0033 · 설정 화면과 계정 탈퇴 안내

- 기록일: 2026-10-21
- 결정: 설정 화면은 `:feature:setting`에 두고 My 탭에서 진입하며 이동 상태는 App이 소유합니다. 알림 토글, 약관 링크, 앱 버전, 로그아웃 확인을 제공합니다. 알림 토글은 현재 화면 상태로만 유지하며 푸시 전달·설정 저장 연동은 후속입니다. 앱 계정 삭제는 YAPP 동아리 탈퇴와 별개로 안내하고, 서버 탈퇴 API가 없으면 삭제 요청을 보내지 않습니다.
- 이유: 확인된 설정 화면을 제공하면서 미구현 계정 삭제·푸시 연동을 완료된 기능처럼 오인하게 하지 않기 위해서입니다.
- 근거: 사용자 요청과 [이슈 #104](https://github.com/YAPP-admin/yapp-plus-android/issues/104).
- 적용 상태: 설정 UI와 App 이동을 유지합니다. 개발 버전의 인증 실행은 DEC-0037에 따라 연결 전까지 비활성화하고 알림 토글은 숨깁니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [아키텍처](architecture.md), [모듈 구조](module-structure.md), `README.md`, `AGENTS.md`, `:feature:setting`, App, My Feature.
- 대체한 결정: 없음.

## DEC-0036 · 비공개 테스트와 실제 개발 브랜치 분리

- 기록일: 2026-10-25
- 결정: `release/v1.0.1`은 임시 비공개 테스트 버전으로 보존하고 실제 서비스 개발은 `develop`에서 진행합니다. 같은 앱 ID `com.yapp.plus`와 Play 비공개 테스트 트랙을 사용합니다. 임시 브랜치를 개발 브랜치에 통째로 병합하지 않으며 필요한 수정만 선별해 반영합니다.
- 이유: 배포 중인 테스트 버전을 유지하면서 실제 서비스의 서버 계약에 맞는 개발을 이어가기 위해서입니다.
- 근거: 현재 세션의 사용자 확정 요청과 [이슈 #125](https://github.com/YAPP-admin/yapp-plus-android/issues/125).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [CONTRIBUTING.md](../../CONTRIBUTING.md), `README.md`, `AGENTS.md`.
- 적용 상태: `release/v1.0.1` 작업 폴더와 브랜치를 보존합니다. 개발 전환은 최신 `develop` 기반의 순차 PR로 진행합니다.
- 대체한 결정: 일반 릴리즈의 develop 재병합 절차에서 임시 `release/v1.0.1`은 제외합니다.

## DEC-0037 · 개발 버전을 YAPP 서버 계약으로 정리

- 기록일: 2026-10-25
- 결정: 임시 테스트 백엔드의 구현·전용 계약·SQL·테스트·운영 문서를 개발 브랜치에서 제거합니다. 일정·출석 인증·보고는 기존 YAPP 어댑터로 연결하고 Google 크레덴셜 획득 코드는 유지합니다. 서버 인증 교환·가짜 가입 완료·프로필 저장은 연결하지 않으며 계약 없는 조회는 준비 중으로 표시합니다.
- 이유: 실제 서버에 없는 API나 로그인 성공을 만들지 않고 서버 구현에 맞춰 기능을 이어가기 위해서입니다.
- 근거: 사용자의 전체 제거 요청과 Google 크레덴셜만 유지하라는 후속 확정, [이슈 #125](https://github.com/YAPP-admin/yapp-plus-android/issues/125), 백엔드 dev 코드와 OpenAPI.
- 반영: App·Domain·Data·Login·Signup·Home·Board·My·Setting, [아키텍처](architecture.md), [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md).
- 적용 상태: YAPP 서버 어댑터와 토큰 저장·갱신 기반을 유지하고 임시 테스트 전용 파일과 관련 결정 기록을 개발 문서에서 정리했습니다. 해당 테스트 버전의 소스·문서·배포 데이터는 임시 릴리즈에 보존합니다. 실제 Google 인증·가입·회원 조회·공지·삭제 연결은 서버 계약 확인 후 구현합니다.
- 대체한 결정: 이전 임시 테스트의 인증·프로필·공지·출석 이력·삭제 연결을 개발 버전에서 종료합니다. 일반 계층 경계와 출석 정책은 유지합니다.

## DEC-0038 · 개발 화면을 원본 Figma에 맞춤

- 기록일: 2026-10-25
- 결정: `develop`의 앱 화면을 사용자가 지정한 Figma 앱 화면 페이지와 비교해 수정합니다. 실제 프레임의 `scale/t*` 타이포그래피, 배치·간격·색상·그래픽을 적용하며 Android 시스템 영역과 승인된 앱 데이터·기능 범위는 유지합니다.
- 이유: 개발 중인 앱의 원본 디자인 불일치를 해결하고, 미연동 기능을 화면 정합성을 위해 임의로 활성화하지 않기 위해서입니다.
- 근거: 현재 세션의 사용자 요청과 [이슈 #126](https://github.com/YAPP-admin/yapp-plus-android/issues/126).
- 반영: [디자인시스템](design-system.md), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), Core 디자인시스템·Login·SignUp·Home·Board·Schedule·My·Setting·App.
- 적용 상태: `develop`에서 PR #127·#128을 병합했고 후속 UI 정리 PR도 반영했습니다. 서버 계약이 없는 회원 정보·점수·공지 기능은 연결 전까지 준비 중으로 유지하며 실제 Google 인증·출석 서버 E2E는 이번 화면 비교 범위에 포함하지 않습니다.
- 대체한 결정: 없음. 비공개 테스트와 실제 서비스 개발의 브랜치 분리 결정은 DEC-0036을 따르고, 서버 연동 범위는 DEC-0037을 따릅니다.

## DEC-0039 · Google 네이티브 인증과 가입을 YAPP 서버에 연결

- 기록일: 2026-10-26
- 결정: Google Credential Manager의 Web Client ID와 매 로그인별 SHA-256 nonce를 사용해 ID Token·원본 nonce를 `POST /api/auth/oidc/google/native-authentications`로 검증합니다. `SIGNED_IN`의 YAPP token 쌍을 암호화 저장하고, `SIGNUP_REQUIRED`는 일회용 registration token을 메모리에만 유지해 `POST /api/users`의 이름·E.164 전화번호 제출로 이어갑니다. 앱 시작 시 저장된 세션을 복원해 인증 목적지를 정합니다.
- 이유: 개발 버전의 Google 로그인과 기존 가입 UI를 실제 서버 계약에 연결하고, 인증 정보의 수명과 세션 복원 경계를 분명히 하기 위함입니다.
- 근거: 사용자 제공 API 계약, [백엔드 APIDOC의 Google Native OIDC 인증 및 가입 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/dev/APIDOC.md), [Android Credential Manager 공식 구현 안내](https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation).
- 반영: `:domain`의 인증 계약과 전화번호 변환, `:data`의 인증·가입 DataSource와 Repository, App Hilt·세션 복원·내비게이션, Login·Signup Feature, `AGENTS.md`, `README.md`, [아키텍처](architecture.md), [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md).
- 적용 상태: dev API와 통신하도록 로컬 `local.properties`에 제공된 개발 API host를 지정했습니다. 2026-10-27 실기기에서 실제 Google 로그인, 가입, 암호화 세션 저장과 프로세스 재시작 후 메인 복원을 확인했습니다. 인증 후 Navigation의 메인 스레드 위반을 수정했고 앱 빌드·lint, 관련 모듈 단위 테스트 43건을 통과했습니다.
- 추가 확인: 같은 날 사용자 요청으로 dev 계정을 `DELETE /api/users/me`로 탈퇴시켜 성공 `204`, 기존 세션 거절 `401`, 로컬 token 삭제와 로그인 복귀를 확인했습니다. 서버는 계정·동아리 통합 탈퇴를 제공합니다. 연결 상태는 [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#계정-기수-통합-탈퇴)을 따릅니다.
- 대체한 결정: DEC-0037의 Google 인증 교환·가입 연결 후속 상태를 완료합니다. 공지·회원 프로필·출석 조회 미연동 범위는 유지합니다. 로그아웃·통합 탈퇴 적용 상태는 이후 DEC-0041에서 정합니다.

## DEC-0040 · 가입 필드 오류와 이름 수정 시 전화번호 유지

- 기록일: 2026-10-26
- 결정: 가입은 이름·전화번호를 함께 제출하고 서버의 `fieldErrors`를 입력별로 표시합니다. 이름만 오류이면 이름 입력으로 돌아가고, 수정 후 기존 전화번호로 바로 재제출합니다. 두 필드 모두 오류이면 이름을 먼저 고친 뒤 전화번호도 수정합니다. 전화번호 중복은 전화번호 입력 오류로 처리합니다.
- 이유: 오류가 난 입력으로 돌아가 수정하게 하면서 오류가 없는 전화번호의 재입력을 생략하기 위함입니다.
- 근거: 사용자의 명시적 구현 요청, dev 서버의 입력 오류 응답과 [백엔드 가입 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/dev/APIDOC.md#8-user-가입-완료).
- 반영: `RegistrationFieldError`, 가입 오류 DTO·Repository 매핑, Signup ViewModel·Route·입력창·Preview·테스트, App 인증 후 화면 이동과 opt-in 실서버 가입 E2E, [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [설계 패턴](design-patterns.md).
- 적용 상태: 이름 화면 복귀·전화번호 유지·이름 화면 재제출·수정 상태 복원·동시 필드 오류·전화번호 중복 처리를 로컬 작업 트리에 구현했습니다. 관련 단위 테스트 22건, 변경 모듈 ktlint, App debug 빌드·lint를 통과했습니다. 2026-10-27 Samsung 실기기와 실제 dev 서버에서 Google 신규 인증 → 이름 101자 제출 `400` → 이름 화면 오류 표시 → 이름만 수정 → 동일한 E.164 전화번호로 재제출 `200` → 가입 완료·메인 진입·Activity 재생성을 E2E로 통과했고 프로세스 종료·재시작 후에도 메인 세션 복원을 확인했습니다. 번호 중복 `409`의 입력창 표시도 별도로 확인했습니다. 가입 토큰은 메모리 전용으로 유지하며 만료 시 기존 로그인 복귀를 따릅니다.
- 대체한 결정: DEC-0039의 일반적인 가입 실패 처리에 필드별 복구 동작을 구체화합니다.

## DEC-0041 · 로그아웃과 계정·기수 통합 탈퇴 연결

- 기록일: 2026-10-27
- 결정: 로그아웃은 `DELETE /api/auth/sessions/current`에 현재 refresh token을 전달하고 서버 성공 뒤 로컬 token 쌍을 삭제해 로그인 화면으로 이동합니다. 실패하면 현재 세션을 보존하고 재시도할 수 있게 합니다. `DELETE /api/users/me`는 앱 계정만 삭제하는 API가 아니라 모든 기수 소속과 세션을 종료하고 개인정보를 비식별화하는 통합 탈퇴입니다. 사용자가 확인한 뒤 Bearer access token으로 요청하고, 서버 성공 뒤에만 로컬 token을 삭제해 로그인 화면으로 이동합니다.
- 이유: 기존 설정의 앱 계정 삭제 안내를 실제 서버 계약과 일치시키고, 서버에서 처리되지 않은 탈퇴를 로컬 세션 삭제로 완료 처리하지 않기 위함입니다.
- 근거: 사용자의 확정 요청과 [이슈 #149](https://github.com/YAPP-admin/yapp-plus-android/issues/149), [백엔드 인증·로그아웃 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/dev/api/src/main/kotlin/backend/yappplus/auth/AuthController.kt), [백엔드 통합 탈퇴 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/dev/api/src/main/kotlin/backend/yappplus/auth/UserWithdrawalController.kt).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md), [아키텍처](architecture.md), [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), `AGENTS.md`, `README.md`, Domain·Data 인증 Repository와 설정 문구·App 인증 흐름.
- 적용 상태: 빌드 복구 [PR #154](https://github.com/YAPP-admin/yapp-plus-android/pull/154), Domain [PR #153](https://github.com/YAPP-admin/yapp-plus-android/pull/153), Data [PR #155](https://github.com/YAPP-admin/yapp-plus-android/pull/155), 설정 안내 [PR #156](https://github.com/YAPP-admin/yapp-plus-android/pull/156)을 순서대로 반영했습니다. App 실행 콜백·성공 후 로그인 복귀·오류 재시도·중복 방지와 취소 후 로딩 해제를 연결했습니다. App 단위 테스트 8건, API 35 에뮬레이터 UI 테스트 6건, App debug 빌드·lint·KtLint를 통과했습니다. 실제 Settings 서버 E2E는 확인하지 못했습니다.
- 대체한 결정: DEC-0033의 앱 계정 삭제와 YAPP 동아리 탈퇴를 별도 처리한다는 정책을 대체합니다. 설정 화면 구조와 다른 알림·약관 정책은 유지합니다.

## DEC-0042 · 앱 기능 명세서 ver 2를 화면 요구 기준으로 반영

- 기록일: 2026-10-26
- 결정: 사용자가 제공한 [기능 명세서 `🟠APP (ver 2)` 탭](https://docs.google.com/spreadsheets/d/1K-2VwMPkoT8kq-bujUIMetTPKal11Iql2GUmMd1M7eE/edit?gid=848576421#gid=848576421)을 화면의 목표 요구로 기록합니다. Android에는 Google 로그인을 적용하며 시트의 iOS 전용 Apple 로그인 요구를 Android로 확대하지 않습니다.
- 이유: 갱신된 기능 명세와 후속 화면 요구를 현재 제품 정책에서 추적하기 위해서입니다.
- 근거: 사용자의 2026-10-26 Wiki 갱신 요청과 시트의 변경 표시. Drive 개정 이력은 제공되지 않아 변경 열과 기존 APP 탭을 대조했습니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md)의 `앱 기능 명세서 ver 2` 절.
- 적용 상태: 문서에 목표와 현재 구현을 구분해 기록했습니다. DEC-0039의 YAPP 서버 인증·가입 결정은 현재 구현 기준으로 유지합니다. 멤버십 연결·승인, 팀 사진 출석·검수, 공식 회원·출석 조회, 공지·알림 서버 연결은 후속입니다. 탈퇴 보존 문구의 범위와 기간은 미확정으로 유지합니다.
- 대체한 결정: 없음.

## DEC-0043 · My 출석 조회 연결과 Figma UI 기준

- 기록일: 2026-10-29
- 결정: My의 출석 점수·이력은 확인된 사용자 API에 연결하고, 화면·별도 이력 이동·설정·확인 팝업은 Figma를 따릅니다. Figma에 없는 앱 버전·탈퇴 문의 이메일·확장 안내를 제거합니다. 서버와 탈퇴 문구의 차이를 설명한 뒤 사용자가 Figma 원문을 명시적으로 재확인했습니다. 서버의 통합 탈퇴·비식별화·이력 보존·실패 시 세션 보존은 변경하지 않습니다. 미지원 API에 대해서는 사용자가 “api 연결만 비워놔”라고 명시했으므로 Figma UI를 유지하고 조회값을 `—`로 표시하며 API·문의 URL 연결만 비워 둡니다. 알림 토글은 화면 상태만 변경합니다.
- 이유: 준비 중 화면에서 제공되는 실제 출석 조회로 전환하고, 요청된 UI/UX 기준과 구현을 맞추기 위해서입니다.
- 근거: 사용자의 마이페이지 구현 요청·탈퇴 문구 후속 답변, [Figma](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=222-40302), [이슈 #160](https://github.com/YAPP-admin/yapp-plus-android/issues/160), [서버 API 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/dev/APIDOC.md).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [아키텍처](architecture.md), [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md), [디자인시스템](design-system-components.md), AGENTS·README, Domain·Data·My·Setting·App.
- 적용 상태: 로컬 구현과 빌드·lint·ktlint·단위 58건·API 35 UI 13건 검증을 완료했습니다. 사용자용 프로필·지각 면제권·알림 설정·문의 URL과 진행률 산식은 미확인입니다. 해당 UI는 유지하고 API 연결과 산식만 비워 두었습니다. 서버 응답을 임의 계산이나 예시 값으로 대체하지 않습니다. Domain 계약·Data·공통/설정 UI와 My 요약 컴포넌트는 PR #162~#171로 병합했습니다. 2026-10-30 추가 적용: PR #174·#175·#178로 My 프로필·메인·별도 내역 UI와 조회·이동을 반영했습니다.
- 대체한 결정: DEC-0033/DEC-0038의 앱 버전·추가 탈퇴 안내 유지, DEC-0041의 화면 안내 문구, DEC-0042의 My 출석 조회 미연결 상태를 갱신하며 My·설정의 미지원 필드 숨김을 이 작업에 한해 UI 유지로 대체합니다. 통합 탈퇴 서버 계약과 다른 기능 범위는 유지합니다.


## DEC-0044 · 서버에 존재하는 사용자 API의 후속 연결

- 날짜: 2026-10-30
- 결정: 사용자의 “api 연동 마저해줘”, “서버에있는것만진행해”에 따라 확인된 서버 계약을 연결합니다. 로그인·가입 응답의 이름을 세션과 함께 저장해 My에 표시하고 공지 목록·상세·읽음, 홈 주간 공지와 사전 보고를 연결합니다. 지각 보고는 현재 사용자 Controller가 허용하는 `LATE`를 사용하며 추가 시간 선택은 제거합니다.
- 근거: [이슈 #161](https://github.com/YAPP-admin/yapp-plus-android/issues/161), [백엔드 f1d29f4](https://github.com/YAPP-admin/yapp-plus-backend/tree/f1d29f44bfbf10793baabce7c0e2f2efdf3a307c), Figma 공지 상세·보고 시트.
- 적용 상태: API·화면 연결, 전체 모듈 debug 빌드·lint, ktlint, 관련 단위 테스트 97건(Data 52·Network 23·Board 4·Home 9·My 9), API 35 UI 테스트 18건과 Wiki 검사를 완료했습니다. 검증은 Fake·MockEngine·에뮬레이터를 사용했으며 실제 서버 계정으로 E2E 요청을 수행하지 않았습니다. 팀 사진 presign·업로드·제출과 푸시 기기 등록·해제는 Domain·Data·App 조립까지 구현하며, 본인 membershipId·팀원 목록과 Android Firebase 설정을 확인하기 전에는 UI 제출·실제 푸시 수신을 완료로 간주하지 않습니다. 이름이 없던 기존 저장 세션은 다음 로그인 성공부터 이름을 표시합니다. 미확인 회원 정보·면제권·알림 설정·문의 연결은 비워 둡니다.
- 추가 적용: PR #172~#178로 가입 Route 정리, App 조립, My·홈·게시판의 화면과 API 연결을 영역별로 나누어 병합했습니다. 최종 통합 코드에서 전체 단위 테스트 129건, 전체 debug 빌드·lint·ktlint와 테스트 APK 빌드를 통과했습니다. 동일 기능 코드의 API 35 UI 테스트 18건도 다시 통과했습니다.
- 대체한 결정: DEC-0038·DEC-0042·DEC-0043의 공지·보고·이름 미연결 상태를 갱신합니다. Figma UI·문구 기준과 확인되지 않은 값의 빈 표시 정책은 유지합니다. 서버 조회 계약이 없는 관리자 전용 API를 사용자 토큰으로 대체 호출하지 않습니다.

## DEC-0045 · Data 모델의 매핑을 원본 타입에 캡슐화

- 기록일: 2026-10-30
- 결정: 직접 소유하는 DTO·Data 모델의 매핑은 확장 함수 대신 원본 타입 내부의 `toData()`·`toDomain()` 멤버 함수로 둡니다. DataSource·Repository는 해당 함수를 호출해 변환 결과를 사용합니다.
- 이유: 변환 책임을 원본 모델에 모으고 요청·저장소 코드와 분리하기 위함입니다.
- 근거: 현재 세션에서 `AttendanceScoreResponse.toData()`와 같은 매핑을 수신 타입 내부로 캡슐화하라는 사용자 요청.
- 반영: [설계 패턴](design-patterns.md), 출석 점수·이력 DTO와 Data 모델. 같은 작업의 공지 매핑에도 적용합니다.
- 적용 상태: 출석 점수·이력과 공지 매핑에 반영했으며 기존 검증·변환 동작을 유지합니다.
- 대체한 결정: 없음. Data의 DTO·Domain 변환 소유권과 계층 의존성은 유지합니다.

## DEC-0046 · My 본인 프로필 조회 계약과 표시

2026-11-09. My에서 변경된 이름과 소속 정보를 확인할 수 있도록 본인 프로필 조회를 추가하기로 했습니다.

- My는 `GET /api/users/me`에서 서버가 선택한 소속과 이름을 조회합니다. 정상 무소속을 조회 실패와 구분하며, 지원하지 않는 회원 구분·직군은 해당 항목만 `—`로 표시합니다. [이슈 #185](https://github.com/YAPP-admin/yapp-plus-android/issues/185), [백엔드 프로필 조회 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/c26950683839f46d6778c2ba0e651a77cec27146/APIDOC.md#L1235-L1258)
- 소속 유무와 미기록 직군은 Domain에서 각각 표현합니다. 아직 지원하지 않는 회원 구분·직군 값은 `UNKNOWN`으로 표현합니다. 표시 문구와 세션 이름을 사용하는 조건은 [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md#my-프로필의-회원-구분과-직군)과 [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#my-본인-프로필-조회)에 반영했습니다.
- Domain과 UI에 이어 인증 Data 어댑터와 My Feature 연결을 구현했습니다. DEC-0043과 DEC-0044의 My 프로필 계약 미확인 범위를 갱신합니다.

## DEC-0047 · Android 런처와 푸시의 YAPP 아이콘

- 기록일: 2026-11-09
- 결정: Android 앱 표시 이름은 `Yapp`입니다. Figma 앱 아이콘의 주황색 그라데이션과 흰색 Y 심볼을 Android 런처에 사용합니다. 푸시의 작은 아이콘에는 같은 심볼을 투명 배경의 단색 벡터로 사용합니다.
- 근거: 사용자의 앱 아이콘 교체와 푸시 아이콘 적용 요청, [Figma 앱 아이콘](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1167-25275).
- 반영: [디자인시스템](design-system.md#yapp-로고), App 런처 및 푸시 리소스.
- 적용 상태: Android 7 계열의 기본·원형 아이콘, Android 8 이상의 적응형 아이콘, 푸시 아이콘을 XML 리소스로 연결했습니다.
- 대체한 결정: 없음.

## DEC-0049 · My 이용 문의 채널

- 기록일: 2026-11-09
- 결정: My의 이용 문의를 선택하면 YAPP 카카오톡 채널을 엽니다.
- 근거: 사용자가 제공한 [YAPP 카카오톡 채널](https://pf.kakao.com/_aGxofd).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [설계 패턴](design-patterns.md), App의 My 탭 이동 연결.
- 적용 상태: My 이용 문의의 콜백에서 채널 주소를 엽니다.
- 대체한 결정: DEC-0043의 문의 링크 연결 대기 상태를 갱신합니다.

## DEC-0050 · 현재 서버 계약을 이용한 기기별 알림 설정

- 기록일: 2026-11-09
- 결정: 알림 토글은 설치별 수신 선택으로 저장하고 현재 세션의 FID 등록·해제 API에 연결합니다. 서버 성공 뒤 선택을 확정하며 OFF는 재시작·재로그인·FCM 토큰 변경에도 유지합니다. Android 권한은 별도로 확인하고 실패·재시도를 표시합니다. 계정 전체 동의나 다른 기기의 설정, 알림함 조회는 바꾸지 않습니다.
- UI 보완(2026-11-09 사용자 지적): 기기별 동작의 의미를 화면 문구 추가 승인으로 해석하지 않습니다. 임의로 추가했던 상시 설명 문구를 제거하고 Figma의 알림 행을 유지합니다.
- 이유: 서버에 확인된 기기 등록·해제 계약으로 사용자가 선택한 기기의 푸시 수신을 제어하기 위해서입니다. 서버에 없는 계정별 boolean 계약은 만들지 않습니다.
- 근거: 사용자의 기기별 알림 구현 승인(세션 합의), [이슈 #199](https://github.com/YAPP-admin/yapp-plus-android/issues/199), [백엔드 API 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/e2c2612a8652dc9c76f6ce7b6c26e97dbe8348c6/APIDOC.md).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#기기별-알림-설정), [모듈 구조](module-structure.md), Domain의 NotificationPreferenceRepository 계약. 설정 UI·DataStore 저장과 App 기기 등록·해제 조율자, ViewModel·Route를 연결했습니다.
- 적용 상태: 저장소·자동 동기화·설정 화면의 조회·변경·권한·재시도 연결을 완료했습니다. 실제 서버와 Firebase를 통한 발송·수신 E2E는 별도 확인이 필요합니다.
- 대체한 결정: DEC-0043의 알림 토글 화면 상태 및 API 연결 대기 정책을 기기별 연결로 갱신합니다. 탈퇴 문구·이력 보존·면제권 계약의 범위는 유지합니다.

## DEC-0051 · 알림 조회 실패의 원형 재시도 버튼

- 기록일: 2026-11-09
- 결정: 조회 실패 시 스위치 자리에 restart_alt 원형 버튼을 표시합니다. 재조회 중에는 비활성화하고 성공하면 스위치로 복원합니다. 조회 실패의 별도 텍스트 재시도 행을 제거하며 ON/OFF 변경 실패의 재시도는 유지합니다.
- 이유: 알림 제어 위치에서 조회를 다시 시도할 수 있도록 합니다.
- 근거: 사용자의 디자인 변경 요청, [Google restart_alt 아이콘](https://fonts.google.com/icons?icon.query=restart_alt), [PR #201](https://github.com/YAPP-admin/yapp-plus-android/pull/201).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#android-시스템-알림-설정), 설정 UI·Preview·UI 테스트. 아이콘은 공식 SVG에서 변환하고 Apache-2.0 라이선스를 앱 assets에 포함합니다.
- 적용 상태: UI는 PR #201에 반영했고 App ViewModel·Route에서 실제 재조회와 중복 요청 방지를 연결했습니다.
- 대체한 결정: 기존 알림 조회 실패의 텍스트 재시도 행을 원형 버튼으로 변경합니다.

## DEC-0052 · 가입 요청에서 자동 승인 여부 결정

- 기록일: 2026-11-14. 정책은 2026-11-08에 확정했습니다.
- 결정: 서버가 가입 요청을 처리할 때 사전 등록 명단을 기준으로 자동 승인 여부를 결정합니다. Android 가입 흐름에서 별도 승인 대기 화면과 대기 상태 복원을 제외합니다.
- 이유: 자동 승인과 운영진 검토용 `PENDING` 모두 가입 성공 시 `SIGNED_IN`을 반환하므로 앱은 공통 가입 완료 흐름을 사용합니다.
- 근거: 사용자가 확정한 가입 정책을 기록한 로컬 커밋 `5e8510d`, [백엔드 자동 승인 정책](https://github.com/YAPP-admin/yapp-plus-backend/issues/91), [이슈 #206](https://github.com/YAPP-admin/yapp-plus-android/issues/206).
- 반영: [제품 정책의 회원가입과 승인](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#회원가입과-승인), [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md).
- 적용 상태: 현재 앱은 가입 성공 시 세션을 저장하고 완료 화면을 거쳐 메인으로 이동합니다.
- 대체한 결정: DEC-0042의 가입 후 운영진 연결을 기본으로 하던 흐름과 앱의 승인 대기·복원 요구.

## DEC-0053 · 홈·My 초기 조회 병렬화와 단일 로딩 표시

- 기록일: 2026-11-14. 동작은 2026-11-09에 확정했습니다.
- 결정: 홈은 이번 주 세션과 주간 공지를 병렬 조회합니다. My는 본인 프로필과 출석 점수를 병렬 조회하고, 출석 내역에서는 첫 이력 페이지도 함께 요청합니다. 각 화면은 초기 요청이 끝날 때까지 로딩 표시 하나를 사용합니다.
- 근거: 사용자의 홈·My API 병렬 호출과 단일 인디케이터 요청, [이슈 #205](https://github.com/YAPP-admin/yapp-plus-android/issues/205).
- 반영: [설계 패턴](design-patterns.md#viewmodel과-요청), 홈·My Feature의 요청 상태, 화면, 테스트와 Debug Preview.
- 적용 상태: 두 Feature의 초기 조회와 로딩 표시에 적용했습니다. My는 프로필 조회 중과 실패 시 세션 이름을 표시하며 요청별 재시도와 이력 페이지 조회를 제공합니다.
- 대체한 결정: 없음.

## DEC-0054 · 세션 주소 표시와 기기 거리 확인

- 2026-11-14 사용자가 세션까지의 거리를 기기에서 확인하고 코드 출석 흐름을 유지하기로 결정했습니다.
- 홈과 일정에 조회한 도로명주소와 상세주소를 표시합니다. 홈은 유효한 기준 좌표가 있는 세션에서 위치 권한 확인과 일회성 거리 조회를 제공합니다. 기기 위치·거리 결과는 서버로 보내거나 영구 저장하지 않습니다.
- [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#세션-주소와-기기-거리-확인)에 반영하고 세션 조회 매핑, 홈·일정 UI, Android 위치 요청을 연결했습니다. [Android 이슈 #209](https://github.com/YAPP-admin/yapp-plus-android/issues/209), [백엔드 이슈 #107](https://github.com/YAPP-admin/yapp-plus-backend/issues/107)

## DEC-0055 · 사전 보고 마감과 홈 출석 후 이동

- 기록일: 2026-11-18
- 결정: 모든 사전 보고는 세션 시작 전까지만 제출하며 세션 정보가 없으면 제출하지 않습니다. 출석 코드 확인은 4자리 입력 후 활성화하고, 출석 완료 버튼으로 My 점수를 확인합니다. 문서화된 활동 기수 없음은 일반 오류와 구분합니다.
- 근거: 사용자의 미구현 항목 구현·PR·병합 요청과 [Figma 확인 댓글](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x#2010796754), [이슈 #210](https://github.com/YAPP-admin/yapp-plus-android/issues/210).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#홈-사전-보고와-활동-기간-안내-2026-11-18), Domain 접수 마감, Data 오류 변환, 홈·일정 UI와 App 이동.
- 적용 상태: Android 구현에 적용합니다. 서버 마감 강제는 후속이며 팀 사진은 사용자 확인에 따라 계약 대기로 유지합니다.
- 대체한 결정: 결석 사전 보고의 시작 2일 전 접수 제한. 감점 인정 정책은 변경하지 않습니다.

## DEC-0056 · 홈 출석 인증 완료와 사진 검토 상태 복원

- 기록일: 2026-11-22
- 결정: 홈은 이번 주 세션 조회의 `CHECKED_IN`을 인증 완료로, `PENDING_APPROVAL`을 사진 검토 대기로 표시합니다. 직접 코드 인증에 성공하면 완료 화면을 열며, 홈을 다시 조회할 때는 현재 서버 상태를 표시합니다. 인증 완료 카드는 DEC-0055의 점수 확인 버튼을 제공합니다.
- 근거: [백엔드 이번 주 세션 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/0f2ddbdf0c9aa6a8b754225d9c6938ab70097322/APIDOC.md#L312-L322), [Figma 상태 복원 논의](https://www.figma.com/file/LUFGoDnVmwJT43QhecBI8x#2013000555), 사용자 구현 요청과 [Android 이슈 #215](https://github.com/YAPP-admin/yapp-plus-android/issues/215).
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#수정된-홈-화면과-연결-흐름), Domain·Data 응답 상태와 홈 카드에 적용했습니다. 사진 제출 상세 조회는 당시 회원용 계약 확인을 기다렸으며, 이후 확인한 범위는 [사용자 팀 출석 조회](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#사용자-팀-출석-조회)를 따릅니다.
- 대체한 결정: 없음.

## DEC-0057 · Android 코드 출석 위치 조건

- 기록일: 2026-11-23
- 결정: Android도 코드 제출 직전에 정확한 위치를 확인합니다. 새 측정의 오차 50m 이하와 세션까지 거리 100m 이내를 모두 충족한 경우 코드 검증 API를 호출합니다.
- 근거: 사용자가 Android와 iOS의 코드 출석 조건을 맞추도록 요청했습니다. [iOS 기능 명세](https://github.com/YAPP-admin/yapp-plus-frontend/blob/cc90b35ed70b9c1cca466f1d256fd20739017aef/specs/026-location-attendance/spec.md), [Android 이슈 #217](https://github.com/YAPP-admin/yapp-plus-android/issues/217)
- 적용 상태: [코드 출석 위치 조건](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#코드-출석-위치-조건)과 Android의 출석 확인 흐름에 적용했습니다. 위치 확인 결과는 기기에서 현재 시도에만 사용합니다.
- 대체한 결정: DEC-0054의 코드 입력 뒤 위치 조건 없이 제출하던 동작. 홈의 거리 확인은 유지합니다.

## DEC-0058 · Android 사전 출결 보고 사유 필수

- 기록일: 2026-11-23
- 결정: 지각·조퇴·결석 사전 보고에는 30자 이내의 사유가 필요하며, 빈 값과 공백뿐인 값은 제출을 차단합니다.
- 근거: 사용자의 Android·iOS 정합성 구현 요청, [iOS 사전 출결 보고 명세](https://github.com/YAPP-admin/yapp-plus-frontend/blob/cc90b35ed70b9c1cca466f1d256fd20739017aef/specs/020-member-attendance-submit/spec.md), [Android 이슈 #222](https://github.com/YAPP-admin/yapp-plus-android/issues/222)
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#사전-보고-사유-검증), Android Domain 규칙, 홈 확인 버튼과 ViewModel의 제출 경로에 반영했습니다. 백엔드 요청은 기존 형식을 사용합니다.
- 대체한 결정: 제품 정책에서 Android 홈 사유를 선택 입력으로 허용하던 규칙.

## DEC-0059 · 이번 주 세션 유형과 종료 시각

- 기록일: 2026-11-24
- 결정: 홈은 이번 주 세션의 `REGULAR`·`TEAM` 유형과 종료 시각을 서버 조회에서 받습니다. 유형은 출석 진입 경로를, 시작·종료 시각은 팀 세션 시간 안내를 결정하는 데 사용합니다.
- 근거: [백엔드 이번 주 세션 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/9269de0f3e7a08b81d61d34beab9270554eb3ad8/APIDOC.md#L334), [Figma 팀 사진 안내](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1091-11966), [Android 이슈 #225](https://github.com/YAPP-admin/yapp-plus-android/issues/225).
- 적용 상태: Data 어댑터가 두 필드를 Domain으로 전달하며 홈은 팀 출석 화면 분기와 사진 제출 시간창에 사용합니다.

## DEC-0060 · 팀 출석 제출 사진 열람

- 기록일: 2026-11-24
- 결정: 팀 사진 검토 카드에서 접근 권한이 있는 제출 사진을 열람합니다. 열람 시 사용자 조회로 같은 사진의 유효한 링크를 확인한 뒤 불러옵니다.
- 근거: [백엔드 사용자 사진 조회 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/9269de0f3e7a08b81d61d34beab9270554eb3ad8/APIDOC.md#L299-L331), [Figma 팀 사진 검토](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1091-4728), [Android 이슈 #225](https://github.com/YAPP-admin/yapp-plus-android/issues/225).
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#사용자-팀-출석-조회)과 Android 홈에 반영했습니다. 이미지 링크가 없으면 열람을 제공하지 않으며 이미지 캐시에는 저장하지 않습니다.

## DEC-0061 · 일정 조회 결과와 공통 ViewModel

- 기록일: 2026-11-24
- 결정: 홈·일정 탭의 두 일정 조회는 Domain의 `YappResult`로 성공과 기능별 실패를 전달합니다. `:core:ui`의 `BaseViewModel`이 요청 실행과 상태 갱신을 공유하고, 각 화면이 요청별 로딩·재시도와 표시 상태를 결정합니다.
- 근거: 사용자가 두 화면에 적용할 설계와 `:core:ui` 배치를 승인했습니다. [Android 이슈 #234](https://github.com/YAPP-admin/yapp-plus-android/issues/234)
- 적용 상태: `SessionScheduleRepository`의 두 조회가 `YappResult`를 반환하고, 홈과 일정 탭은 `:core:ui`의 `BaseViewModel`에서 그 결과를 화면 상태로 반영합니다. [설계 패턴](design-patterns.md#홈과-일정-탭의-일정-조회) · [모듈 구조](module-structure.md)

## DEC-0062 · 사용자 뒤풀이·정산 연결

- 기록일: 2026-11-25
- 결정: Android 커뮤니티에서 초대 목록·단일 참석 응답·참석자 조회를 제공하고, 정산은 사용자 계약의 자격·증빙·revision·납부 상태를 따릅니다.
- 근거: [사용자 뒤풀이 및 정산 API](https://github.com/YAPP-admin/yapp-plus-backend/blob/45e4cdf55d43f5cfcbb0a876a9ec48d52e06f3d4/APIDOC.md#afterparty--기수-초대-및-참석-조사), [Figma 뒤풀이](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1421-13412), [Android 이슈 #238](https://github.com/YAPP-admin/yapp-plus-android/issues/238).
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산) 및 Android 커뮤니티·홈·My·알림 이동에 적용했습니다.

## DEC-0063 · 알림 토글에서 Android 시스템 설정 열기

- 기록일: 2026-11-25
- 결정: 설정 화면에서 별도의 “휴대폰 설정에서 알림 허용하기” 행을 제거합니다. 알림 토글은 현재 상태와 무관하게 Android 앱 알림 설정을 열고, 돌아온 뒤 Android 권한·알림 채널 상태를 표시합니다. 기기별 선택은 시스템 상태에 맞추고 서버 등록·해제는 백그라운드에서 동기화합니다. 서버 실패는 화면의 설정 실패·재시도 UI로 노출하지 않습니다.
- 이유: 사용자가 별도 행 대신 상단 알림 토글에서 시스템 알림 설정 기능을 제공하라고 명확히 요청했습니다.
- 근거: 사용자 명시 요청(2026-11-25), [기기별 알림 설정](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#기기별-알림-설정), [이슈 #199](https://github.com/YAPP-admin/yapp-plus-android/issues/199).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#기기별-알림-설정), [설계 패턴](design-patterns.md), AGENTS.md, App 알림 Route·ViewModel·기기 동기화와 `:feature:setting`의 토글 섹션.
- 대체한 결정: DEC-0050의 Android 권한과 앱 선택을 별도로 화면에서 조작하는 흐름. 기기별 선택 저장과 YAPP 서버 기기 API 계약은 유지합니다.
- 적용 상태: 앱 알림 설정을 토글에서 열고 화면 복귀 시 시스템 상태와 저장 선택을 맞춘 뒤 자동 동기화를 요청합니다.

## DEC-0064 · Android 버튼 리플 제거

- 기록일: 2026-11-25
- 결정: Android 버튼과 클릭 가능한 행·탭·선택 컨트롤에서 리플을 제거하고 기존 클릭·비활성화·접근성 동작을 유지합니다.
- 근거: 사용자가 공통 확장 함수로 버튼의 리플을 제거해 달라고 요청했습니다.
- 적용 상태: [설계 패턴](design-patterns.md#route와-content)과 Designsystem 공통 컴포넌트, 기능 화면의 버튼에 적용했습니다.

## DEC-0065 · 커뮤니티 목록의 단일 로딩 표시

- 기록일: 2026-11-25
- 결정: 커뮤니티 목록에서 요청마다 로딩 표시를 하나만 사용합니다. 진입·필터 변경·다음 페이지 조회는 목록 안에, 당겨서 새로고침은 상단에 표시합니다.
- 근거: 커뮤니티 목록의 첫 조회에서 목록과 상단 로딩 표시가 동시에 나타났습니다.
- 적용 상태: [설계 패턴](design-patterns.md#viewmodel과-요청)과 Android 커뮤니티 목록에 반영했습니다.

## DEC-0066 · Android 구현 전 Figma·Notion 원본 확인

- 기록일: 2026-11-25
- 결정: 기능 요구와 화면 표현의 근거를 구분합니다. Android UI와 제품 동작의 원본을 구현 전에 확인하고 QA에서 같은 화면·상태를 대조합니다. 원본으로 확정할 수 없는 항목은 확인 뒤 적용합니다.
- 근거: 사용자가 출결 보고 선택 표시와 홈 거리 확인 UI의 디자인 근거를 지적하고 같은 문제가 반복되지 않도록 문서화해 달라고 요청했습니다.
- 적용 상태: [원본 확인 절차](README.md#figmanotion-원본-확인), [AGENTS.md](../../AGENTS.md), [PR 템플릿](../../.github/pull_request_template.md)에 반영했습니다.
- 검증 기록: [2026-11-25 Android QA](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-25-android-qa.md).

## DEC-0067 · 홈 세션 카드의 거리 조회 UI 제거

- 기록일: 2026-11-25
- 결정: Figma 홈 세션 카드에 맞춰 독립 거리 확인·재확인 버튼과 측정 결과를 제거합니다. 기기 위치는 코드 출석 확인 흐름에서 조회합니다.
- 근거: 사용자가 홈에 거리 확인 버튼이 없음을 확인했습니다. [Figma 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-16033)
- 대체한 결정: DEC-0054와 DEC-0057에서 유지하던 홈 수동 거리 확인.
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#세션-주소와-기기-거리-확인)과 Android 홈의 화면·Preview·테스트에 반영했습니다.

## DEC-0068 · 홈 사전 보고 안내 표시 조건

- 기록일: 2026-11-25
- 결정: 홈의 출결 보고 안내를 조회된 세션의 시작 전에 표시합니다.
- 근거: 사용자가 세션 시작 전이라는 렌더링 조건을 확인했습니다. [Figma 메인 - None](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-16229)
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#홈-사전-보고와-활동-기간-안내-2026-11-18)과 Android 홈에서 기존 사전 보고 마감 조건을 사용합니다.

## DEC-0069 · 홈 세션 주소와 비활성 출석 버튼

- 기록일: 2026-11-25
- 결정: 홈 세션 카드의 장소 정보는 장소명과 도로명주소를 사용합니다. 비활성 출석 버튼은 Figma의 버튼·글자 색을 사용하며 세션 시작 안내는 `7일 14:00에 세션이 시작돼요` 형식으로 표시합니다.
- 근거: 사용자가 홈 상세주소 제외와 비활성 출석 버튼의 색·날짜 형식을 확인했습니다. [Figma 메인 - None](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-16229)
- 대체한 결정: DEC-0054의 홈 상세주소 표시.
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#세션-주소와-기기-거리-확인)과 [홈 디자인 토큰](design-system.md#수정된-홈-디자인-토큰)에 반영했습니다.

## DEC-0070 · 커뮤니티 뒤풀이 목록의 Figma 디자인

- 기록일: 2026-11-25
- 결정: 커뮤니티 첫 화면에 Figma의 뒤풀이 탭·필터·마감 배지·날짜 형식을 적용합니다. 마감과 종료 항목은 투표 마감으로 표시하고 투표 수는 서버의 `respondedCount`를 사용합니다.
- 근거: 사용자가 커뮤니티 뒤풀이 원본 디자인을 적용해 달라고 요청했습니다. [Figma 뒤풀이 목록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1437-6052), [Figma 마감 목록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1755-17663)
- 적용 상태: Android 뒤풀이 목록에 반영했습니다. 모임 탭은 비활성 표시이며, 뒤풀이 알림 점은 표시 조건을 확인할 때까지 보류합니다. [Notion 12차 회의](https://app.notion.com/p/yapp-workspace/12-41f2106a0e848169a49bff10af13b2ef), [사용자 뒤풀이 API](https://github.com/YAPP-admin/yapp-plus-backend/blob/4c6bbf7351e5433e7e0a07858eca6ace52102ace/APIDOC.md#L1530-L1535)

## DEC-0071 · 정산하기와 정산 수정 화면의 Figma 디자인

- 기록일: 2026-11-25
- 결정: 정산 작성·수정 폼과 인원·은행 선택에 Figma 디자인을 적용합니다. 인원 조회와 검색은 사용자 API의 정산 후보 범위를 따릅니다. 소수점 옵션은 계산 결과에 적용합니다.
- 근거: 사용자가 정산하기 화면에 Figma 디자인을 적용해 달라고 요청했습니다. [Figma 정산하기](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-16848), [정산할 사람](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-17112), [Notion 12차 회의](https://app.notion.com/p/yapp-workspace/12-41f2106a0e848169a49bff10af13b2ef)
- 적용 상태: Android 정산 폼과 [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산)에 반영했습니다.

## DEC-0072 · 알림 토글에서 Android 앱 알림 설정 열기

- 기록일: 2026-11-25
- 결정: 설정 화면에서 별도의 “휴대폰 설정에서 알림 허용하기” 행을 표시하지 않습니다. 알림 토글을 ON으로 바꾸려는데 Android 권한이나 알림 채널이 꺼져 있으면 토글 동작으로 앱 알림 설정을 엽니다. 설정에서 돌아와 알림을 허용한 경우 기존 기기 등록 요청을 진행하고, 서버 성공 뒤에만 ON 선택을 저장합니다. 허용되지 않은 경우 기존 선택을 다시 조회하며 변경하지 않습니다.
- 이유: 사용자가 별도 안내 행을 제거하고 알림 토글에서 같은 휴대폰 설정 기능을 제공하도록 요청했습니다.
- 근거: 사용자 명시 요청(2026-11-25), [기기별 알림 설정](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#기기별-알림-설정)의 기존 선택·기기 등록 계약. 확인한 [Figma UI 페이지](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487)에는 설정 화면과 알림 권한 문구가 없었고, 연결된 [Notion 정책 원문](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84800f9abfef181b090892)은 현재 연동 계정에서 찾을 수 없었습니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#기기별-알림-설정), App의 알림 설정 Route·ViewModel, `:feature:setting`의 상태·섹션·리소스와 Preview.
- 적용 상태: OS 권한 확인, 앱 알림 설정 진입, 돌아온 뒤 허용 상태 확인과 기존 서버 등록 흐름을 연결했습니다. OFF 저장과 서버 성공 뒤 선택 확정 규칙은 유지합니다.
- 대체한 결정: 없음. DEC-0050의 기기별 알림 선택·서버 등록·권한 분리 원칙을 유지하며 설정 진입 동작을 구체화합니다.

## DEC-0073 · 정산 등록 완료·현황·송금·MY 목록의 Figma 디자인

- 기록일: 2026-11-25
- 결정: Android에 Figma의 정산 등록 완료, 정산 현황, 송금, 보낼 돈·받을 돈을 연결합니다. 서버가 돌려준 요청 인원과 수금 현황을 표시하고, 정산 상태는 사용자 API로 변경합니다.
- 근거: 사용자가 남은 정산 흐름에 Figma 디자인을 적용해 달라고 요청했습니다. [Figma 정산 등록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-16692), [Figma 정산 현황](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1805-19959), [사용자 정산 API](https://github.com/YAPP-admin/yapp-plus-backend/blob/4c6bbf7351e5433e7e0a07858eca6ace52102ace/APIDOC.md#L1557-L1572)
- 적용 상태: Android와 [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산)에 반영했습니다. 송금 완료 날짜와 정산 목록의 미확인 표시는 사용자 응답에 필요한 값이 추가될 때까지 보류합니다.

## DEC-0075 · 홈 정규 세션의 출석 완료 카드

- 기록일: 2026-11-25
- 결정: 홈에서 정규 세션의 `CHECKED_IN`을 달력의 주황색 출석 배지와 회색 비활성 `출석했어요!` 버튼으로 표시합니다. 출석 점수와 내역은 My 탭에서 확인합니다.
- 근거: 사용자가 홈 출석 완료 카드를 Figma에 맞게 적용해 달라고 요청했습니다. [Figma 출석 후 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-18070) · [앱 기능 명세](https://docs.google.com/spreadsheets/d/1K-2VwMPkoT8kq-bujUIMetTPKal11Iql2GUmMd1M7eE/edit#gid=848576421&range=E12:J12) · [Android 이슈 #261](https://github.com/YAPP-admin/yapp-plus-android/issues/261)
- 대체한 결정: DEC-0055·DEC-0056의 홈 출석 완료 카드에서 My 점수 확인으로 이동하는 동작.
- 적용 상태: Android 홈 카드, [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#수정된-홈-화면과-연결-흐름)과 [홈 디자인 토큰](design-system.md#수정된-홈-디자인-토큰)에 반영했습니다.

## DEC-0076 · 이번 주 세션의 필수 장소명

- 기록일: 2026-11-25
- 결정: 이번 주 세션 객체의 `location`은 필수 문자열입니다. 장소명이 누락되거나 null인 세션 응답은 기존 일정 조회 실패 경로로 처리합니다.
- 근거: 사용자가 이번 주 세션 `location`의 non-null 계약을 확인했습니다. [백엔드 주간 세션 API](https://github.com/YAPP-admin/yapp-plus-backend/blob/dev/APIDOC.md#사용자-앱-이번-주-세션) · [Android 모델 변경](https://github.com/YAPP-admin/yapp-plus-android/commit/762a6d7d9bfafde214f92e3e64092bb4b2c6b6c3)
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#현재-서버-연결)과 Data·Home 테스트에 반영했습니다.

## DEC-0077 · 홈 복귀 자동 조회 제거와 팀 출석 모듈 분리

- 기록일: 2026-11-25
- 결정: 홈의 이번 주 세션과 주간 공지는 HomeViewModel 생애 동안 최초 한 번 병렬 조회합니다. 앱이 백그라운드에서 돌아올 때 자동 재조회하지 않습니다. 사용자가 홈을 당겨 갱신하면 일정과 공지를 병렬 재요청하고 조회 중에도 기존 콘텐츠를 유지합니다. 팀 출석 화면·상태·ViewModel·리소스는 `:feature:main:home:team`이 소유하고 `:feature:main:home`이 조립합니다.
- 근거: 사용자가 홈 복귀 때 발생하는 API 재호출을 제거하고 당겨서 새로고침을 추가했으며, 기존 Home 하위 모듈 패턴에 맞춰 팀 출석을 분리하도록 요청했습니다. [이슈 #225](https://github.com/YAPP-admin/yapp-plus-android/issues/225)
- 반영: [설계 패턴](design-patterns.md#viewmodel과-요청), [모듈 구조](module-structure.md), Home·Home Team Feature.
- 적용 상태: 초기 조회를 한 번으로 제한하고 당겨서 새로고침을 추가했으며 팀 모듈 연결을 마쳤습니다.

## DEC-0078 · 팀 출석 승인과 업로드 실패 안내

- 기록일: 2026-11-25
- 결정: 본인의 팀 세션 출석이 확정되면 홈에서 승인 안내를 표시합니다. 사진 업로드 단계의 실패는 선택을 보존해 재시도할 수 있게 안내합니다. 제출 결과가 불확실한 경우 홈에서 상태를 확인하도록 안내합니다.
- 근거: 사용자가 확인한 디자인 차이 수정을 요청했습니다. [Figma 팀 출석 승인](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1167-23597) · [Figma 업로드 실패](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1167-24549) · [사용자 팀 사진 API](https://github.com/YAPP-admin/yapp-plus-backend/blob/d3110417a8b24644629a966b80cbf5bf1db4e9f1/APIDOC.md#L337-L361) · [Android 이슈 #264](https://github.com/YAPP-admin/yapp-plus-android/issues/264)
- 적용 상태: 홈의 팀 사진 흐름과 [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#사용자-팀-출석-조회)에 반영했습니다.

## DEC-0079 · 커뮤니티 모임 탭 활성화

- 기록일: 2026-11-25
- 결정: 커뮤니티에서 `모임`을 선택할 수 있게 하고 `전체·소모임·번개` 필터를 표시합니다. 모임 목록 API 연결 전에는 준비 중 안내를 표시합니다.
- 근거: 사용자가 소모임 탭 활성화를 요청했습니다. [Figma 모임 목록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1792-40688) · [Android 이슈 #268](https://github.com/YAPP-admin/yapp-plus-android/issues/268)
- 적용 상태: 커뮤니티 화면과 [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-모임)에 반영했습니다.
- 대체: DEC-0070의 모임 탭 비활성 표시를 대체합니다.

## DEC-0080 · 홈 사전 보고 말풍선의 주간 표시 시간

- 기록일: 2026-11-25
- 결정: 홈의 사전 보고 말풍선은 조회된 세션이 속한 주의 월요일 오전 9시부터 세션 시작 직전까지 표시합니다. 두 시각은 서울 기준입니다.
- 근거: 사용자가 월요일 오전 9시부터 표시하고 세션 시작 시 숨기도록 요청했습니다. [Android 이슈 #277](https://github.com/YAPP-admin/yapp-plus-android/issues/277)
- 원본 확인: Figma 홈에서 말풍선 문구와 위치를 확인했습니다. Notion 원문은 연동 계정에서 열리지 않았습니다. [Figma 홈 말풍선](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-16229) · [Notion 정책 원문](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84800f9abfef181b090892)
- 적용 상태: Android 홈과 [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#홈-사전-보고와-활동-기간-안내-2026-11-18)에 반영했습니다.
- 대체한 결정: DEC-0068의 말풍선 표시 조건.

## DEC-0081 · Debug와 Release 앱 설치 분리

- 기록일: 2026-11-25
- 결정: Debug 앱은 `applicationId` `com.yapp.plus.debug`와 런처 이름 `Yapp (Debug)`를 사용합니다. Release 앱은 기존 `com.yapp.plus`와 `Yapp`을 유지합니다. Debug와 Release를 한 기기에 함께 설치할 수 있으며 Firebase Android 앱과 Google OAuth Android 클라이언트는 각 앱 ID에 맞게 등록합니다.
- 이유: 사용자가 디버그 앱과 릴리즈 앱을 분리하도록 요청했습니다.
- 근거: 사용자 명시 요청(2026-11-25), [Android 이슈 #280](https://github.com/YAPP-admin/yapp-plus-android/issues/280).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#개발과-비공개-테스트-배포), [모듈 구조](module-structure.md), [README](../../README.md), [기여 규칙](../../CONTRIBUTING.md), [AGENTS.md](../../AGENTS.md), App Gradle 설정과 Debug 앱 이름.
- 적용 상태: Gradle Debug applicationId 접미사와 Debug 런처 이름을 적용했습니다. Firebase 설정 파일은 비밀 설정 파일이므로 저장소 외부에서 각 앱 ID로 관리합니다.
- 대체한 결정: 없음. Release 앱 ID와 Play 배포 경로는 유지합니다.

## DEC-0082 · Android 런처 이름 YAPP+

- 기록일: 2026-11-25
- 결정: Release 앱 런처 이름은 `YAPP+`, Debug 앱 이름은 `YAPP+ (Debug)`로 표시합니다. 앱 ID는 Release `com.yapp.plus`, Debug `com.yapp.plus.debug`를 유지하고 기존 아이콘을 바꾸지 않습니다.
- 이유: 사용자가 앱 이름을 `YAPP+`로 변경하도록 요청했습니다.
- 근거: 사용자 명시 요청(2026-11-25), Google Play Console 화면에서 확인한 최신 프로덕션 `1.0.2 (5)`.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#개발과-비공개-테스트-배포), [모듈 구조](module-structure.md), [README](../../README.md), [기여 규칙](../../CONTRIBUTING.md), [AGENTS.md](../../AGENTS.md), App 이름 리소스.
- 적용 상태: 런처 이름을 반영하고 다음 릴리즈를 `versionName` `1.0.3`, `versionCode` `6`으로 설정했습니다. Release AAB는 `release/v1.0.3`에서 생성합니다.
- 대체한 결정: DEC-0047의 Android 앱 표시 이름과 DEC-0081의 variant 런처 이름만 대체합니다. 아이콘과 앱 ID는 유지합니다.

## DEC-0083 · 로그인 오류 팝업과 제보 채널

- 기록일: 2026-11-26
- 결정: 로그인 오류 팝업에 Figma의 문구와 `닫기`·`제보하기` 버튼을 표시합니다. 제보 버튼은 기존 YAPP 카카오톡 문의 채널을 엽니다.
- 근거: 사용자가 첨부한 디자인과 수정 요청, [Figma 로그인 오류 팝업](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=375-11316), [기존 문의 채널 DEC-0049](#dec-0049--my-이용-문의-채널), [Android 이슈 #232](https://github.com/YAPP-admin/yapp-plus-android/issues/232). 연결된 계정에서 Notion 정책 원문을 열 수 없었습니다.
- 반영: Android 로그인 화면, [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#오류-안내와-복구), [공통 컴포넌트](design-system-components.md).

## DEC-0084 · 출결 보고 완료, 팀 사진 반려, 공지 상세 오류 화면

- 기록일: 2026-11-26
- 결정: 출결 보고 완료 토스트는 Figma의 색상·타이포그래피·여백을 적용합니다. 팀 사진 반려 시트는 서버에서 제공한 반려 사유를 표시하고, 내용이 없으면 해당 영역을 표시하지 않습니다. 공지 상세 조회 실패는 뒤로가기와 왼쪽 정렬 제목·설명, 일러스트가 있는 화면으로 표시합니다.
- 근거: 사용자 디자인 정합성 수정 요청, [Figma 출결 보고 완료](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=526-13920), [Figma 팀 사진 반려](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1167-24774), [Figma 공지 상세 오류](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=222-40786), [서버 팀 사진 조회 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/710ebabad349cb5d8b5c47a896cc5ca7df68bbe8/APIDOC.md#L339-L362). 연결된 계정에서 Notion 정책 원문을 열 수 없었습니다.
- 반영: 홈·팀 출석·게시판, [공통 컴포넌트](design-system-components.md#홈-figma-변형), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#오류-안내와-복구).
- 관련 이슈: [#263 출결 보고 토스트](https://github.com/YAPP-admin/yapp-plus-android/issues/263), [#264 팀 출석 안내](https://github.com/YAPP-admin/yapp-plus-android/issues/264), [#232 Android 오류 화면](https://github.com/YAPP-admin/yapp-plus-android/issues/232).

## DEC-0087 · 회원 탈퇴 진행 상태의 로딩 표시

- 기록일: 2026-11-26
- 결정: 통합 탈퇴 요청 중에는 “탈퇴 처리 중이에요” 텍스트를 화면에서 숨기고, 기존 컴팩트 확인 팝업 안에 브랜드 색상의 원형 로딩 인디케이터를 표시합니다. 취소·확인 동작은 계속 숨기며 접근성 레이블은 유지합니다.
- 이유: 사용자가 탈퇴 중 텍스트 대신 로딩 프로그래스바를 표시하도록 요청했습니다.
- 근거: 사용자 명시 요청(2026-11-26), [Figma 탈퇴 확인 팝업](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=222-48230). 진행 상태 표현은 사용자의 이번 요청을 적용합니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#figma-기준-my와-설정), [디자인시스템 공통 컴포넌트](design-system-components.md), `:core:designsystem`의 `YappAlertDialog`, `:feature:setting`의 `AccountDeletionDialog`.
- 적용 상태: 서버 탈퇴 진행 중에만 텍스트 대신 원형 인디케이터를 표시합니다. 확인 문구와 서버 성공·실패 처리 계약은 유지합니다.
- 대체한 결정: 없음.

## DEC-0088 · 이번 주 팀 세션의 장소명 응답 처리

- 기록일: 2026-11-26
- 결정: 이번 주 세션 조회에서 `TEAM`의 `location: null`을 정상 응답으로 읽습니다. `REGULAR`의 장소명은 필수 문자열입니다.
- 이유: 장소명이 없는 팀 세션도 홈에서 기존 팀 출석 카드와 출석 상태를 표시해야 합니다.
- 근거: 실기기에서 받은 서버 응답과 [백엔드 이번 주 세션 응답 모델](https://github.com/YAPP-admin/yapp-plus-backend/blob/b4a9242cf50590240127c0093b41e9dd52111fb2/api/src/main/kotlin/backend/yappplus/session/CurrentWeekSessionController.kt#L38-L52), [Figma 팀 출석 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=810-11509), [Android 이슈 #290](https://github.com/YAPP-admin/yapp-plus-android/issues/290).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#현재-서버-연결), `:data`의 이번 주 세션 응답 모델과 매핑.
- 적용 상태: Data는 `TEAM`의 null 장소명을 기존 모델의 빈 문자열로 변환하고 서버의 세션 유형·시각·출석 상태를 전달합니다.
- 대체한 결정: DEC-0076의 팀 세션 필수 장소명.

## DEC-0089 · 정규 세션 출석 가능 시간

- 기록일: 2026-11-26
- 결정: 정규 세션의 코드 출석은 세션 시작 20분 전부터 세션 종료 시각까지 가능합니다.
- 이유: Notion의 출석 가능 시간과 11월 25일 Figma 코멘트의 시작 30분 전부터 당일 23:59까지라는 안내가 달라 사용자에게 적용 기준을 확인했습니다.
- 근거: 사용자 확인, [Notion 화면 및 기능별 정책 2026](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84800f9abfef181b090892), [Figma 코멘트](https://www.figma.com/file/LUFGoDnVmwJT43QhecBI8x#2022617813).
- 적용 상태: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#세션과-출석-대상)에 확인 근거를 추가했습니다. Android의 코드 출석 가능 여부는 이번 주 세션 조회의 서버 상태를 따릅니다.

## DEC-0090 · 공통 ViewModel의 일회성 이벤트 Channel

- 기록일: 2026-11-26
- 결정: `BaseViewModel<S, E>`가 `Channel.BUFFERED` 기반 이벤트 Flow와 발행 함수를 제공하고, Route는 `ObserveAsEvents`로 수집합니다. 상태 변환 안에서는 이벤트를 발행하지 않으며 복원이 필요한 처리 결과는 UI 상태로 유지합니다.
- 이유: 홈 사전 보고 완료 토스트를 Boolean 상태와 소비 확인 콜백 대신 일회성 이벤트로 처리합니다.
- 근거: 사용자 명시 요청(2026-11-26), [Android 이슈 #292](https://github.com/YAPP-admin/yapp-plus-android/issues/292).
- 반영: [설계 패턴](design-patterns.md#viewmodel과-요청), [아키텍처](architecture.md), [모듈 구조](module-structure.md), `:core:ui`와 홈 사전 보고 이벤트 연결.
- 적용 상태: 보고 성공 후 시트를 닫고 `ReportCompleted`를 발행합니다. `HomeRoute`는 기존 토스트를 표시하며 `isReportComplete`와 `acknowledgeReportComplete()`를 제거했습니다. 출석 인증의 결과 상태는 유지합니다.
- 대체한 결정: 없음.

## DEC-0091 · 게시판 일회성 이벤트와 Route의 ToastManager 전달

- 기록일: 2026-11-26
- 결정: 게시판 읽음 처리 실패를 `BaseViewModel`의 `ReadFailed` 이벤트로 전달하고 `BoardRoute`가 `ObserveAsEvents`로 처리합니다. 홈·게시판 Route는 App에서 생성·유지한 `YappToastManager`를 필수 매개변수로 받습니다.
- 이유: 화면의 Boolean 토스트 상태와 내부 ToastManager 생성을 공통 이벤트 처리와 명시적인 UI 의존성 전달로 바꿉니다.
- 근거: 다른 화면에도 같은 패턴을 적용하고 ToastManager를 Route에서 받으라는 사용자 명시 요청(2026-11-26), [Android 이슈 #292](https://github.com/YAPP-admin/yapp-plus-android/issues/292).
- 반영: [설계 패턴](design-patterns.md#viewmodel과-요청), [모듈 구조](module-structure.md), App 내비게이션과 홈·게시판 Route·게시판 ViewModel.
- 적용 상태: 공지 ID가 일치할 때만 실패 토스트를 표시하고, 읽음 처리 취소 뒤 도착한 결과는 이벤트로 발행하지 않습니다. ViewModel은 ToastManager 의존성을 갖지 않습니다.
- 대체한 결정: 없음.

## DEC-0092 · 홈 진입 시 알림·위치 권한 요청

- 기록일: 2026-11-26
- 결정: 홈 탭에 진입할 때 Android 13 이상에서 알림 권한이 없고 저장된 알림 선택이 ON이면 알림 권한을 먼저 요청합니다. 정밀 위치 권한이 없으면 대략적·정확한 위치 권한을 이어서 요청합니다. 홈 진입에 따른 각 권한 자동 요청은 권한별 한 번만 표시합니다. 위치 조회는 출석 가능한 세션에서 사용자가 코드 출석을 확인할 때만 수행합니다.
- 이유: 사용자가 홈 진입 시 알림·위치 권한을 요청하도록 명시했습니다. 기존 알림 OFF 선택과 코드 확인 시 위치 조회 정책은 유지합니다.
- 근거: 사용자 명시 요청(2026-11-26), [Figma 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-16033)에는 앱 자체 권한 안내 UI가 없습니다. [Android 이슈 #288](https://github.com/YAPP-admin/yapp-plus-android/issues/288). 연결된 Notion 정책 원문은 이전 확인에서 계정에 404로 열렸습니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#코드-출석-위치-조건), [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#기기별-알림-설정), [설계 패턴](design-patterns.md), App의 MainActivity·홈 탭 진입 콜백.
- 적용 상태: 홈 탭 진입을 App의 권한 요청 시작점으로 연결하고, 필요한 권한 요청을 순서대로 표시합니다.
- 대체한 결정: DEC-0057의 코드 확인 시 위치 권한 요청 시점. 알림의 설치별 선택과 시스템 설정 동작(DEC-0050, DEC-0072)은 유지합니다.

## DEC-0093 · 홈 하위 모듈의 ViewModel 주입

- 기록일: 2026-11-27
- 결정: 홈 하위 모듈은 자신이 소유한 ViewModel을 해당 Route에서 `hiltViewModel()`로 가져옵니다. 홈은 필요한 화면 입력과 콜백을 넘겨 하위 Route를 연결합니다.
- 이유: 팀 출석 카드와 사진 제출·열람, 승인 안내가 모듈 내부에서 같은 ViewModel을 사용하도록 주입과 상태 수집을 옮깁니다.
- 근거: 사용자 명시 요청, [Android 이슈 #294](https://github.com/YAPP-admin/yapp-plus-android/issues/294).
- 반영: [설계 패턴](design-patterns.md#route와-content), [모듈 구조](module-structure.md), 홈·팀 출석 Route.
- 적용 상태: `HomeTeamAttendanceRoute`가 팀 출석 ViewModel을 주입하고 팀 사진 새로고침을 조율합니다. 알림함 Route는 이미 같은 방식으로 자체 ViewModel을 가져옵니다.
- 대체한 결정: 없음.

## DEC-0094 · 팀 출석 인증 사진 전체 화면 열람

- 기록일: 2026-11-27
- 결정: 팀 출석 인증 사진을 전체 화면 검은 배경에서 원본 비율로 표시합니다. 제목과 확인 버튼은 유지하고, 확인 버튼이나 시스템 뒤로 가기로 닫을 수 있습니다. 로딩·사진 없음·오류 상태도 같은 검은 화면에서 표시합니다.
- 이유: 사용자가 인증 사진을 볼 때 화면 전체를 검은 배경으로 표시해 달라고 요청했습니다.
- 근거: 사용자 명시 요청(2026-11-27), [Figma 팀 사진 검토 카드](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1091-4728), [Android 이슈 #297](https://github.com/YAPP-admin/yapp-plus-android/issues/297). Figma에는 사진 카드만 있고 뷰어 표현은 없으며, 연결된 Notion 정책 원문은 404로 확인할 수 없어 기존 제품 정책을 사용했습니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#사용자-팀-출석-조회), `:feature:main:home:team`의 사진 뷰어와 Preview.
- 적용 상태: 전체 화면 Dialog와 검은 배경, 비율 유지 사진 표시, 상태별 안내를 적용했습니다.
- 대체한 결정: 없음.

## DEC-0095 · 홈 팀 세션 카드의 세션 이름

- 기록일: 2026-11-27
- 결정: 홈 팀 세션 카드의 제목에 이번 주 세션 응답의 `session.name`을 사용합니다.
- 이유: 홈에서 이번 주 팀 세션의 실제 이름을 확인할 수 있어야 합니다.
- 근거: 사용자 명시 요청(2026-11-27). Figma의 업로드 가능과 검토 중 상태에서 제목의 문장 형식을 확인했습니다. Notion 정책 원문은 404를 반환했습니다. [Figma 업로드 가능 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=810-11509) · [Figma 검토 중 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1091-4728) · [Notion 정책 원문](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84800f9abfef181b090892) · [Android 이슈 #305](https://github.com/YAPP-admin/yapp-plus-android/issues/305)
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#수정된-홈-화면과-연결-흐름), `:feature:main:home:team`의 팀 세션 카드와 Preview.
- 적용 상태: 서버 이름으로 `이번 주는 … 세션이에요` 제목을 표시합니다.
- 대체한 결정: 없음.

## DEC-0096 · 팀 출석 완료 확인과 홈 탭 복귀

- 기록일: 2026-11-27
- 결정: 메인 홈과 일정 알림 경유 홈은 메인 내비게이션에 저장된 `sessionId`별 팀 출석 완료 확인 기록을 공유합니다. 동일 세션·개인 출석 상태인 홈 탭 복귀에서는 진행 중이거나 완료된 팀 사진 조회를 재사용합니다.
- 이유: 홈 진입 경로가 바뀌어도 확인한 완료 시트가 닫힌 상태를 유지하고, 탭을 오갈 때 같은 사진 조회를 줄입니다.
- 근거: 사용자 승인, [Android 이슈 #302](https://github.com/YAPP-admin/yapp-plus-android/issues/302). [Figma 팀 출석 승인](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1167-23597)에서 완료 시트와 확인 버튼을 확인했습니다. [Notion 정책 원문](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84800f9abfef181b090892)은 연결된 계정에서 404를 반환했습니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#사용자-팀-출석-조회), [설계 패턴](design-patterns.md#viewmodel과-요청), 홈·팀 출석 Route와 App 내비게이션.
- 적용 상태: 완료 확인을 메인 목적지 범위의 `SavedStateHandle`에 저장합니다. 홈 탭을 떠날 때 사진 제출·열람 흐름을 정리하고 재진입 시 기존 조회를 사용합니다. 세션·출석 상태 변경과 명시적 갱신 시 다시 조회합니다.
- 대체한 결정: DEC-0078 적용 당시의 홈 진입 경로별 완료 확인 범위.

## DEC-0097 · 홈의 팀 출석 완료 확인 모듈

- 기록일: 2026-11-27
- 결정: `:feature:main:home:approval`이 팀 출석 완료 확인 기록과 ViewModel을 소유합니다. 홈이 완료 확인 Route와 팀 출석 Route를 연결합니다.
- 이유: 팀 출석 완료 확인은 메인 내비게이션에서 공유하고, 팀 사진 조회·제출·열람은 각 홈 진입 경로에서 관리합니다.
- 근거: 사용자 요청. [Android 이슈 #302](https://github.com/YAPP-admin/yapp-plus-android/issues/302).
- 반영: [모듈 구조](module-structure.md), [설계 패턴](design-patterns.md#route와-content), 홈 하위 모듈의 Gradle 연결.
- 적용 상태: `approval`의 Route가 메인 내비게이션 범위의 ViewModel을 가져와 `sessionId`별 확인 상태와 콜백을 홈에 제공합니다. 홈은 팀 출석 Route에 시트 표시 가능 여부와 확인 콜백을 전달합니다.
- 대체한 결정: DEC-0093 당시의 팀 출석 완료 확인 상태 배치.

## DEC-0100 · 로컬 Figma와 실제 앱을 같은 상태로 대조하는 디자인 QA

- 기록일: 2026-11-30
- 결정: 로컬에 열린 Figma Desktop을 computer use로 하나씩 확인하며 실제 앱의 같은 화면·상태와 비교하는 디자인 QA 절차를 사용합니다. 설치 빌드·기기 배율·프레임 링크·비교 캡처를 기록하고, Preview와 테스트 렌더링은 설치 앱과 별도로 판정합니다. Android 실기기의 adb 조작·캡처·정보 조회는 사용자 허용 범위에서 사용합니다.
- 이유: 디자이너의 Discord QA 사례를 참고해 실제 대조를 수행하면서 재사용할 디자인 QA 스킬을 만들라는 요청입니다. 버전·상태·창 크기가 다른 근거를 섞지 않도록 합니다.
- 근거: 사용자 명시 요청 및 계획 실행 승인(2026-11-30), 실기기 adb 사용 허용. [실제 QA 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-design-qa.md).
- 반영: [Figma·Notion 원본 확인](README.md#figmanotion-원본-확인), 개인 설치 스킬 `~/.codex/skills/design-qa/`.
- 적용 상태: Play 설치 앱 1.0.6(12) 확인과 기존 테스트 APK의 보조 렌더링에 적용하고 스킬·기록 템플릿을 작성했습니다. 제품 정책 변경이나 앱 코드 수정은 포함하지 않습니다.
- 대체한 결정: 없음. DEC-0065의 원본 확인 절차를 디자인 QA에 구체화합니다.

## DEC-0101 · Android와 iOS의 공통 디자인 기준

- 기록일: 2026-11-30
- 결정: 모든 앱 디자인은 Android와 iOS에 동일한 기준을 적용합니다. QA의 `[앱-iOS]` 태그는 발견 플랫폼이며 Android 적용을 제외하는 근거가 아닙니다. 확정된 최종 디자인 수정 요청을 양쪽에 적용하고, 기존 Figma 프레임에 이전 표현이 남아 있으면 그 미반영 상태도 기록합니다.
- 이유: 보고 Checkmark 요청을 iOS 태그 때문에 Android 적용 결정 필요로 분류한 QA 판정에 대해 사용자가 플랫폼 공통 디자인 기준을 명시했습니다.
- 근거: 사용자 명시 확인(2026-11-30), [디자이너 최종 Checkmark 요청](https://discord.com/channels/1017275030180212916/1575141225298796634/threads/1576597121686306916).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#플랫폼-공통-디자인), [원본 확인 절차](README.md#figmanotion-원본-확인), [DQA-03](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-design-qa.md#dqa-03--보고-선택-표시의-checkmark-미반영), 개인 `design-qa` 스킬.
- 적용 상태: DQA-03을 Checkmark 미반영 불일치로 정정하고 QA·스킬에 공통 기준을 반영했습니다. 앱 코드 수정과 다중 선택 동작 검증은 수행하지 않았습니다.
- 대체한 결정: 없음. DEC-0100의 플랫폼 적용 판정 기준을 구체화합니다.

## DEC-0102 · 확정된 디자인 QA의 Android UI 반영

- 기록일: 2026-11-30
- 결정: 보고 사유 입력란·외부 글자 수, 회색 비활성 보고 버튼, 최종 Checkmark 요청, 빨간색 탈퇴 확인 버튼을 Android에 반영합니다. 오류 안내의 일반 확인 버튼에는 위험 동작 색을 적용하지 않습니다.
- 이유: 사용자가 디자인 QA에서 당장 수정 가능한 항목부터 반영하도록 요청했습니다.
- 근거: [로컬 Figma와 Play 앱의 DQA-01~04](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-design-qa.md), [구현 이슈 #309](https://github.com/YAPP-admin/yapp-plus-android/issues/309), DEC-0101의 공통 디자인 기준.
- 반영: [사전 보고 사유 검증](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#사전-보고-사유-검증), Home 보고 UI, Settings 탈퇴 확인과 공통 Dialog의 위험 동작 변형.
- 적용 상태: 개발 소스에 반영하고 빌드·lint, 기존 홈 단위 테스트 26개와 모의 UI 테스트 4개를 검증했습니다. 기존 Play 설치 버전의 결함 기록과 구분하며, 보고 유형 하나를 받는 기존 서버 계약은 유지합니다. 다중 선택 연동과 서비스 배포는 후속 작업입니다.
- 대체한 결정: 없음. DEC-0101의 디자인 기준을 구현에 적용합니다.

## DEC-0103 · 팀의 SEED Design 사용 기준

- 기록일: 2026-11-30
- 결정: 팀에서 당근의 SEED Design을 사용한다는 사용자 확인을 디자인시스템 기준에 기록합니다. SEED의 공통 디자인 지식과 YAPP Figma·확정된 후속 디자인 요청을 함께 대조합니다.
- 이유: 사용자가 SEED의 공식 스킬 안내를 제공하며 현재 앱 디자인시스템의 변경 필요성을 조사해 달라고 요청했습니다.
- 근거: 사용자 명시 확인(2026-11-30), [SEED 공식 안내](https://seed-design.io/ai-integration/skill), [공식 문서 인덱스](https://seed-design.io/llms.txt).
- 반영: [디자인시스템](design-system.md#seed-사용-기준과-현재-적용-상태), [홈 Figma 변형](design-system-components.md#홈-figma-변형)의 현재 적용 상태 정정.
- 적용 상태: 공통 토큰·컴포넌트의 일부 대응과 남은 차이를 조사했습니다. 전체 토큰 통합·공통 컴포넌트 정비는 제안이며, 이번 기록은 글꼴 교체나 SDK 도입·전면 전환을 확정하지 않습니다.
- 대체한 결정: 없음. DEC-0101~0102의 디자인 근거를 보완합니다.

## DEC-0104 · SEED 공통 입력·선택과 토큰 정비

- 기록일: 2026-11-30
- 결정: 사용자 승인에 따라 공통 Field·Textarea·Checkmark Select Box와 홈 연결을 먼저 구현하고, 공통 색상·간격·모서리와 라이트 Material 테마를 정리하며 나머지 컴포넌트를 명세에 대조합니다. 보고 유형과 제출 검증은 Feature·Domain에 유지합니다.
- 이유: SEED 사용 사실과 현재 구현의 혼재를 조사한 뒤 사용자가 제안한 우선순위를 승인했습니다.
- 근거: 사용자 승인(2026-11-30), [이슈 #311](https://github.com/YAPP-admin/yapp-plus-android/issues/311), [공식 원본과 Figma 대조](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-seed-designsystem.md).
- 반영: [디자인시스템](design-system.md#seed-사용-기준과-현재-적용-상태), [공통 입력과 선택](design-system-components.md#seed-공통-입력과-선택), Core 입력·테마·메트릭과 Home 보고 표현.
- 적용 상태: 선행 PR #310과 토큰·라이트 테마 PR #312가 병합됐습니다. 입력·선택 PR은 최신 develop을 반영해 공통 변경의 중복을 제거하고 각각 검증합니다. 각 구현 상태는 공통 컴포넌트 문서의 적용 현황과 해당 PR의 검증 결과를 따릅니다. 분리 전 통합 빌드·lint·ktlint, Home 단위 26개·UI 11개를 통과했고 Figma Footer의 글꼴·색상·패딩·간격을 확인했습니다. Pretendard JP·기존 계약을 유지하며 다크 테마·전체 상태·모션은 미검증입니다.
- 대체한 결정: DEC-0103의 공통 정비 검토 상태를 승인된 구현 단계로 전환합니다.

## DEC-0105 · 최신 iOS·서버 계약과 Android 정합성

- 기록일: 2026-11-30
- 결정: 사용자 확인에 따라 iOS 비교 저장소는 `yapp-plus-frontend`입니다. 최신 계약의 보고 조회·수정·복수 선택·원문 검증, 종료 날짜·TEAM 상태·제출 가능 여부, 알림 목적지, 인증 거절 후 로그인 복귀와 기존 장소 행 지도 이동을 반영합니다.
- 이유: 이전 사유 검증·단일 제출·새 상태 및 목적지 누락이 서버와 달라 제출 거절이나 홈 조회·이동 실패를 일으킬 수 있습니다.
- 근거: 사용자 요청과 iOS 주소 정정, [서버 dev 04309b9](https://github.com/YAPP-admin/yapp-plus-backend/tree/04309b992259ced3ab064559e4eabb20688105fd), [iOS main e361b49](https://github.com/YAPP-admin/yapp-plus-frontend/tree/e361b49205503c8067a197ef3b61fb6e84603ae1), [이슈 #315](https://github.com/YAPP-admin/yapp-plus-android/issues/315).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#최신-서버-계약-정합성-2026-11-30), [비교 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-api-consistency.md), Domain·Data·Core UI/Network·Home·App.
- 적용 상태: 영역별 연결 PR의 마지막 기능 연결에서 전체 적용을 완료합니다. 이번 작업의 연결 PR 방식은 사용자 승인에 따른 예외이며 일반 병합 정책을 변경하지 않습니다. 검증 결과는 비교 기록을 따릅니다. 사용자가 팀 결과 안내는 현재 방식을 유지하도록 확정했습니다. 서버 사유와 메인 범위 확인 기록을 유지하며 iOS의 고정 사유·기기 저장·지난 결과 자동 안내는 도입하지 않습니다.
- 대체한 결정: DEC-0102의 단일 유형·후속 복수 선택 적용 상태와 이전 사유 길이·공백 제거 기준을 최신 계약으로 갱신합니다. 기존 Figma 배치와 Checkmark 기준은 유지합니다.

## DEC-0106 · Android 출석 이력 상세·소속 팀·팀 사진 승인 알림 반영

- 기록일: 2026-12-08
- 결정: 출석 이력은 서버 상세 출결을 표시하고 지각과 조퇴가 함께 있으면 각각 표시합니다. 이전 운영 API의 단일 출결 응답도 읽습니다. My는 선택된 기수 옆에 배정된 팀명을 표시합니다. 팀 사진 승인 알림은 푸시와 알림함에서 홈을 엽니다.
- 이유: 서버에서 제공한 출결 구분, 소속 팀, 알림 이동을 Android 사용자에게 전달하면서 서버·앱의 배포 시차를 지원합니다.
- 근거: [사용자 앱 서버 변경 공지](https://discord.com/channels/1017275030180212916/1546139043920744448/1579158296449912993), [백엔드 dev 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/3999fe97a184fc5f2d5260854bcce2f01fb20c2b/APIDOC.md), [Figma 출결](https://www.figma.com/file/LUFGoDnVmwJT43QhecBI8x#2032641956), [Figma 소속 팀](https://www.figma.com/file/LUFGoDnVmwJT43QhecBI8x#2028976214), [YAP-7](https://linear.app/yappplus/issue/YAP-7), [YAP-8](https://linear.app/yappplus/issue/YAP-8), [YAP-10](https://linear.app/yappplus/issue/YAP-10).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#figma-기준-my와-설정-2026-10-29), [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md#my-프로필의-회원-구분과-직군).
- 적용 상태: Android 작업 브랜치에 반영했습니다. 강제 업데이트는 [YAP-53](https://linear.app/yappplus/issue/YAP-53)의 서버 계약 확인을 기다립니다.

## DEC-0107 · Android Linear 서브 이슈와 GitHub 작업 연결

- 기록일: 2026-12-08
- 결정: 플랫폼 담당자가 다른 공통 요구사항은 Android 서브 이슈에 GitHub 이슈와 영역별 PR을 연결합니다. GitHub → Linear 동기화로 생성된 이슈를 재사용하고 담당자·완료 기준·검증을 기록합니다.
- 근거: 사용자의 이번 Android 서브 이슈·PR 작성 및 작업 스킬 조정 요청, [작업 이슈 #328](https://github.com/YAPP-admin/yapp-plus-android/issues/328).
- 반영: AGENTS.md의 작업 단계, yapp-consistency-review 스킬과 이슈·PR 프롬프트.
- 적용 상태: Android 저장소 동기화를 사용합니다. 이번 의존 PR은 사용자 요청의 구현 전체를 리뷰할 수 있도록 선행 브랜치를 기준으로 제출하고 선행 병합 후 develop으로 전환해 재검증합니다. 일반 작업의 develop 기준·영역별·800줄 정책은 유지합니다.

## DEC-0108 · 뒤풀이 1차까지만 제공

- 기록일: 2026-12-08
- 결정: 뒤풀이는 1차까지만 제공하고, 2차와 차수별 참석 투표는 제공 범위에서 제외합니다. 참석 여부는 1차에 대한 단일 응답으로 처리합니다.
- 이유·근거: 사용자가 이번 세션에서 뒤풀이를 1차까지만 진행하는 것으로 정책이 결정됐음을 명시했습니다. 이 정책은 Android Wiki에 기록하며, 다른 담당자가 작성한 [YAP-13](https://linear.app/yappplus/issue/YAP-13)의 본문과 상태는 원래대로 유지합니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산).
- 적용 상태: Android는 이미 단일 참석 응답을 사용하므로 이번 결정에 따른 코드 변경은 없습니다. 정산 세부 정책은 기존 논의 중 상태를 유지합니다.
- 대체한 결정: DEC-0062의 단일 참석 응답을 유지하면서, 차수별 투표를 API 계약 미확인 상태에서 제품 제공 범위 제외로 확정합니다. 기존 정산 계약은 변경하지 않습니다.

## DEC-0109 · 회식 다음 날 정산 화면으로 전환

- 기록일: 2026-12-09
- 결정: 회식일 다음 날 한국시간 00:00부터 모든 응답 상태에서 정산 목록과 정산 추가 진입점을 표시합니다. 이전에는 미응답·OPEN·마감 전이면 투표, 응답했으면 내 응답과 마감 전 수정, 마감된 미응답이면 마감 안내를 표시합니다.
- 근거: 사용자가 [Discord 화면 렌더링 조건](https://discord.com/channels/1017275030180212916/1580069770445979648)을 확인해 반영하도록 요청했습니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), Domain 날짜 경계와 Android 상세 화면 분기.
- 적용 상태: 작업 브랜치에 반영했습니다. 실제 정산 요청의 권한과 성공 여부는 서버가 판정합니다.

## DEC-0110 · 받을 돈 정산 현황의 증빙 사진 표시

- 기록일: 2026-12-09
- 결정: 받을 돈의 정산 현황에서 회식 날짜 아래에 증빙 사진 행을 표시합니다. 미송금·송금 완료·전체 완료 상태에 동일한 위치를 사용하고 사진이 없으면 행을 생략합니다. 기존 사진 보기와 만료 URL 재조회 동작을 재사용합니다.
- 근거: 사용자의 Figma 변경 반영 요청, [Figma 정산 현황](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1805-19959), 공통 [YAP-73](https://linear.app/yappplus/issue/YAP-73), Android [YAP-74](https://linear.app/yappplus/issue/YAP-74).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), Community의 정산 현황·공통 사진 보기 UI.
- 적용 상태: Android 작업 브랜치에 반영합니다. 기존 정산 상세 photos 계약을 사용하며 서버와 iOS의 검토·적용은 공통 부모 이슈에서 별도로 추적합니다.

## DEC-0111 · Feature 모듈의 main 중간 경로 제거

- 기록일: 2026-12-09
- 결정: `feature/main` 아래의 모든 모듈을 `feature` 바로 아래로 옮깁니다. Gradle의 `:feature:main:<기능>`은 `:feature:<기능>`으로, namespace·Kotlin 패키지의 `com.yapp.plus.feature.main.<기능>`은 `com.yapp.plus.feature.<기능>`으로 변경합니다. 홈의 attendance·approval·notification·team 하위 구조와 모듈 책임·의존성 방향은 유지합니다.
- 이유·근거: 사용자가 모든 하위 모듈의 main 경로 제거를 명시적으로 확인했습니다. [이슈 #346](https://github.com/YAPP-admin/yapp-plus-android/issues/346).
- 반영: [모듈 구조](module-structure.md), [아키텍처](architecture.md), [설계 패턴](design-patterns.md), [디자인시스템](design-system.md), AGENTS.md·README와 App·Feature의 등록·의존성·소스·테스트 경로.
- 적용 상태: 최신 develop을 기준으로 한 작업 브랜치에서 일괄 변경하고 전체 모듈 연결을 검증합니다. Android 소스 세트 `src/main`과 MainActivity 등 경로 그룹과 무관한 이름은 유지합니다.
- 대체한 결정: DEC-0016의 main 중간 경로만 대체합니다. App의 탭 셸·화면 이동 소유와 기존 Feature 경계는 유지합니다. 이전 결정·QA의 경로 설명은 당시 기록으로 보존하고 파일 링크는 현재 경로로 갱신합니다.

## DEC-0115 · 앱 시작·설정·토큰 갱신 거절의 인증 이동 분리

- 기록일: 2026-12-09
- 결정: `SplashScreen`이 자체 ViewModel로 시작 시 저장된 로그인 정보를 확인하고 메인 또는 로그인 이동 콜백을 호출합니다. App은 콜백을 목적지에 연결합니다. 로그아웃·통합 탈퇴는 설정에서 요청하고 성공 콜백으로 로그인 화면에 복귀합니다. 앱 실행 중 토큰 갱신 거절은 `AppNavigationRoute`가 처리합니다.
- 근거: 사용자의 인증 흐름 분리 요청과 [작업 이슈 #347](https://github.com/YAPP-admin/yapp-plus-android/issues/347).
- 반영: [아키텍처](architecture.md), [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), Splash·설정 모듈과 App의 내비게이션 연결.
- 적용 상태: Android 구현에 반영했습니다. 설정 성공과 런타임 갱신 거절에는 동일한 백 스택 정리 함수를 사용합니다.

## DEC-0116 · 디자인시스템 중복 토큰과 홈 전용 문구 정리

- 기록일: 2026-12-10
- 결정: 화면 표현을 유지하면서 홈 타이포그래피를 공통 scaleT 토큰으로 통합하고, 홈 기본 버튼을 CallToAction 규격으로 통합합니다. 단일 홈 Feature 전용 문구는 해당 모듈이 소유하고 공유 문구는 공통 리소스에 유지합니다.
- 이유·근거: 사용자가 iOS의 SEED 적용 방식과 Android 직접 구현의 코드량을 비교한 뒤 중복 토큰·버튼 규격과 기능 문구의 정리를 요청했습니다. [이슈 #353](https://github.com/YAPP-admin/yapp-plus-android/issues/353).
- 반영: [디자인시스템](design-system.md), [공통 컴포넌트](design-system-components.md), [모듈 구조](module-structure.md), 공통 테마·버튼과 홈 사용처·문자열 리소스.
- 적용 상태: Android 작업 트리에 반영했습니다. 기존 SEED Compose 직접 구현과 서로 다른 버튼 규격, 기존 Material 타이포그래피 매핑은 유지합니다. 다른 Feature의 전용 문구 이동은 포함하지 않습니다.

## DEC-0117 · 커뮤니티 모임 탭의 준비중 화면

- 기록일: 2026-12-09
- 결정: 사용자 모임 목록 API를 연결하기 전에는 모임 탭에 필터를 표시하지 않고 회색 공사 일러스트와 `아직 준비 중이에요` 문구를 본문 중앙에 표시합니다. 뒤풀이 목록의 조회와 필터 복원은 유지합니다.
- 근거: 사용자의 새 Figma 화면 구현 요청, [Figma 준비중](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2946-17412), [Android 이슈 #350](https://github.com/YAPP-admin/yapp-plus-android/issues/350).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-모임), Community 모임 탭·Preview·탭 전환 테스트.
- 적용 상태: Android 작업 브랜치에서 구현·검증합니다. 모임 API 연결과 실제 목록 필터는 후속 범위입니다.
- 대체한 결정: 기존 준비중 상태의 모임 필터 제공·선택 유지 표현을 새 Figma 기준으로 대체합니다. 뒤풀이와 정산 동작은 유지합니다.

## DEC-0118 · 참여 여부 조사 최초 투표 확인

- 기록일: 2026-12-09
- 결정: 최초 참석·불참 제출 시 선택값에 맞는 투표 확인 창을 표시합니다. 확인 창의 `투표하기`를 눌렀을 때만 요청하며 취소·뒤로 가기는 선택을 유지하고 요청하지 않습니다. 기존 마감·중복 요청 방지와 응답 수정 흐름은 유지합니다.
- 근거: 사용자의 참석·불참 투표 확인 구현 요청, [Figma 참석](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2908-35498), [Figma 불참](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2909-35657), [이슈 #351](https://github.com/YAPP-admin/yapp-plus-android/issues/351).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), 최초 제출 UI·공통 확인 다이얼로그 variant·상태별 Preview·UI 테스트.
- 적용 상태: 작업 브랜치에서 구현·검증합니다. 투표 API와 ViewModel 계약은 유지합니다.

## DEC-0119 · 뒤풀이·정산 목록의 커서 페이징

- 기록일: 2026-12-10
- 결정: 목록 조회에서 Repository가 모든 페이지를 자동 순회하지 않습니다. 화면은 첫 페이지를 표시하고 목록 끝에 도달할 때 서버의 다음 커서를 전달합니다.
- 근거: 사용자가 기존 전체 페이지 헬퍼를 제거하고 본래 의도대로 페이징을 적용하도록 요청했습니다. [서버 API 명세](https://github.com/YAPP-admin/yapp-plus-backend/blob/3999fe97a184fc5f2d5260854bcce2f01fb20c2b/APIDOC.md#settlement--뒤풀이-정산).
- 예외: 정산 작성 후보는 커서 없는 단일 응답을 사용하고, 정산 대상 선택·제출에는 후보의 사용자 ID를 사용합니다. 후보 전체를 자동 선택하지 않고 수정 시 기존 대상을 유지합니다. 내 정산의 뒤풀이별 합계는 해당 정산 그룹을 모두 확인한 후 계산합니다.
- 반영: [설계 패턴](design-patterns.md#viewmodel과-요청), Android 뒤풀이·정산 화면과 단일 페이지 Repository 계약.


## DEC-0120 · 보낼 돈 탭의 미송금 표시

- 기록일: 2026-12-11
- 결정: 조회된 본인 송금 대상 중 미송금이 하나라도 있으면 `보낼 돈` 글자 오른쪽 위에 6dp 주황색 점을 표시합니다. 탭·필터와 무관하게 유지하며 모두 송금 완료면 숨깁니다. 미조회 페이지의 상태를 추정하지 않습니다.
- 근거: 사용자 제공 Figma 캡처와 iOS와 동일하게 적용하라는 요청, [iOS 표시 조건](https://github.com/YAPP-admin/yapp-plus-frontend/blob/1f0b83d628faf2662fb8cb4341b0ae8964791072/apps/web/src/pages/settlement/ui/settlement-list-page.tsx#L41), [Android 이슈 #358](https://github.com/YAPP-admin/yapp-plus-android/issues/358).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), CommunityTab 알림 옵션과 내 정산 목록·Preview·UI 테스트.
- 적용 상태: Android 작업 브랜치에 구현했습니다. 기존 조회·송금 계약을 유지합니다.

## DEC-0121 · 정산 문구 원본 반영과 송금 시각 계약 확인

- 기록일: 2026-12-11
- 결정: 사용자 요청에 따라 보낼 돈 완료 필터와 되돌리기 확인창 설명을 Figma 원문에 맞춥니다.
- 근거: [Figma 목록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1755-18107), [Figma 확인창](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2460-13645), [이슈 #355](https://github.com/YAPP-admin/yapp-plus-android/issues/355).
- 확인 사실: 서버 dev `3999fe97`의 상세·납부 변경 응답에 `statusChangedAt`이 있습니다. `PAID`일 때만 날짜를 표시하며 상세에서 정산자는 null입니다. [서버 명세](https://github.com/YAPP-admin/yapp-plus-backend/blob/3999fe97a184fc5f2d5260854bcce2f01fb20c2b/APIDOC.md#L1679). 배포 환경 응답은 확인하지 않았습니다.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), 완료 필터·확인창 문자열과 기존 UI 테스트 기대값.
- 적용 상태: 문구는 작업 브랜치에 반영했습니다. Android 날짜 DTO·Domain·화면 연결은 후속 범위입니다.
- 대체한 결정: DEC-0073의 날짜 응답 부재에 따른 보류 근거를 최신 계약 확인으로 갱신합니다. 날짜 연동 구현을 완료한 것으로 보지 않습니다.


## DEC-0122 · 송금 완료 날짜의 서버 시각 연결

- 기록일: 2026-12-11
- 결정: 사용자의 시각 반영 요청에 따라 상세·납부 변경 응답의 `statusChangedAt`을 Android에 연결합니다. Figma의 `MM.dd에 송금했어요`를 한국 시각 기준으로 표시하고 미송금 또는 시각 미제공이면 숨깁니다. 기기 현재 시각으로 날짜를 만들지 않습니다.
- 근거: [Figma 송금 완료](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1801-18887), [서버 명세](https://github.com/YAPP-admin/yapp-plus-backend/blob/3999fe97a184fc5f2d5260854bcce2f01fb20c2b/APIDOC.md#L1679), [관련 이슈 #355](https://github.com/YAPP-admin/yapp-plus-android/issues/355).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), 상세 DTO·Domain 시각, 납부 변경 결과 계약, ViewModel·카드·Preview·테스트.
- 적용 상태: 작업 브랜치에 반영했습니다. 배포 환경 실제 응답은 확인하지 않았습니다.
- 대체한 결정: DEC-0121의 Android 날짜 연결 후속 상태를 구현 상태로 갱신합니다.

## DEC-0123 · 송금 날짜의 공통 formatter 재사용

- 기록일: 2026-12-11
- 결정: 사용자 리뷰에 따라 송금 날짜의 `MM.dd` 패턴과 서울 시간대 처리를 `:core:ui`의 `AppDateFormatter.seoulMonthDayDot`으로 옮깁니다. Feature의 함수는 납부 상태와 시각 존재 여부를 판단하고 공통 formatter에 표시 형식을 위임합니다.
- 근거: 사용자의 공통 formatter 재사용 요청, [PR #360](https://github.com/YAPP-admin/yapp-plus-android/pull/360). 기존 `monthDayDot`의 `M.d` 형식은 유지합니다.
- 반영: [설계 패턴](design-patterns.md#viewmodel과-요청), 공통 formatter와 송금 날짜 표시 함수.
- 적용 상태: PR 작업 브랜치에 반영했습니다. 표시 문구와 날짜·상태 계약은 유지합니다.


## DEC-0124 · PR 생성·갱신 전 ktlintCheck 필수 실행

- 기록일: 2026-12-11
- 결정: 사용자의 항상 ktlint 검사 후 PR을 올리라는 요청에 따라 변경 종류와 관계없이 PR 생성·갱신 전에 전체 `./gradlew ktlintCheck`를 실행하고 성공을 확인합니다. 실패를 해결한 뒤 다시 검사하며 baseline 추가·검사 제외로 우회하지 않습니다.
- 근거: 사용자의 명시적 작업 규칙 요청.
- 반영: [기여 규칙](../../CONTRIBUTING.md#로컬-검증), [코딩 컨벤션](coding-conventions.md), AGENTS의 검증 안내, 커밋·PR 명령과 PR 체크리스트.
- 적용 상태: 작업 브랜치에 반영했습니다. 현재 PR에도 전체 검사를 적용합니다.


## DEC-0125 · 송금 상세의 안내·계좌 색상 원본 반영

- 기록일: 2026-12-11
- 결정: 사용자의 송금 상세 컴포넌트 색상 재확인 요청에 따라 안내 박스에 informative 배경·전경색을 적용하고 계좌 박스와 복사 버튼의 회색 채움을 제거합니다. 계좌 박스에는 원본의 옅은 테두리를 적용합니다.
- 근거: 로컬 Figma의 [안내](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1792-16131), [계좌](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-17379)의 색상·테두리 속성과 현재 실기기 화면 대조.
- 반영: [디자인시스템](design-system.md), 공통 색상 토큰, 송금 안내·계좌 UI와 Preview. 다른 정산 안내의 중립색 기본값은 유지합니다.
- 적용 상태: 사용자가 지정한 develop 작업 폴더에 반영했습니다. 기존 복사 Snackbar 수정은 보존했습니다. 전체 ktlintCheck, Designsystem·App 빌드·lint와 실기기 정상 미송금 화면의 색상 대조를 완료했습니다.


## DEC-0126 · 서버 v2 최소 빌드 정책과 Android 시작 연결

- 기록일: 2026-12-11
- 결정: YAP-96의 공개 최소 빌드 API를 세션 복원 전에 호출하고 설치 versionCode가 기준 미만일 때만 업데이트 안내로 진입을 막습니다. 0·동일·초과·조회 실패는 기존 진입을 허용하고, 안내는 Figma 문구와 단일 버튼을 따릅니다. 정책을 저장하지 않고 다음 앱 시작에서 재조회합니다.
- 근거: 사용자의 서버 v2.0.0 반영 요청, [YAP-96](https://linear.app/yappplus/issue/YAP-96), [서버 후보](https://github.com/YAPP-admin/yapp-plus-backend/tree/dd2fcaad56c8b55f079aad49d2bb28876942c3c5), [Figma 강제 업데이트](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2775-15459).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#최소-지원-빌드와-업데이트), [설계 패턴](design-patterns.md), [모듈 구조](module-structure.md), Domain·Data·Splash·App. 정산 후보에 관한 기존 참석자 한정 설명도 현재 전체 승인 회원 계약으로 정정합니다.
- 적용 상태: Android 작업 트리에 구현했습니다. 운영 정책 변경·배포·iOS 구현은 수행하지 않습니다. 이전 DEC-0106의 강제 업데이트 계약 대기 상태를 대체합니다.


## DEC-0127 · 정산 후보의 기수 필터

- 기록일: 2026-12-12
- 결정: 전체 정산 후보를 한 번 조회한 뒤 후보의 `generationIds`와 `GET /api/generations`의 `generationId`를 연결해 클라이언트에서 기수를 필터링합니다. 첫 진입에는 가장 최신 기수를 선택하고 이름 검색을 함께 적용합니다. 복수 기수 소속 후보는 각 해당 기수 목록에 표시하며 선택 상태는 `userId` 기준으로 유지합니다.
- 근거: [공통 요청 YAP-62](https://linear.app/yappplus/issue/YAP-62/정산-후보-응답에-기수-필터용-소속-기수-정보-추가), [서버 필드 YAP-104](https://linear.app/yappplus/issue/YAP-104/backend-정산-후보-응답에-소속-기수-id-목록-추가), [Figma 후보 선택](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-17112).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), 정산 후보 Domain·Data 모델, 기수 목록 Repository와 API 어댑터, 후보 선택 UI.
- 적용 상태: Android 작업 브랜치에 구현했습니다. `ktlintCheck`, App assemble/lint, Data·후보 모듈 단위 테스트를 통과했습니다. 실제 API 배포 환경과 기기 UI 동작은 확인하지 않았습니다. API 조회 실패 시 후보 조회와 이름 검색은 유지하고 기수 목록을 재시도할 수 있습니다.


## DEC-0128 · PR별 기록은 GitHub에서 관리

- 기록일: 2026-12-12
- 결정: GitHub PR 본문에는 관련 GitHub 이슈를 `Related #번호`로 연결하고 PR별 변경·검증·상태를 기록합니다. Linear는 공통 요구사항과 Android 담당 범위를 관리하는 데 사용하되, PR URL·`Refs YAP-번호`·PR마다 반복되는 진행 결과를 Linear에 추가하지 않습니다.
- 근거: 사용자의 PR별 Linear 기록 제거 요청. GitHub 이슈와 PR이 Android 구현·검증의 작업 기록으로 사용됩니다.
- 반영: AGENTS.md, CONTRIBUTING.md, `yapp-consistency-review` 스킬, `.codex/prompts/yapp-pr.md`.
- 적용 상태: 이번 작업과 이후 PR에 적용합니다. 기존 Linear 요구사항·Android 하위 이슈와 GitHub 이슈의 공통 연결은 유지합니다.
- 대체한 결정: DEC-0107의 PR을 Linear 하위 이슈에 연결하고 PR별 검증을 기록하던 부분을 대체합니다. Android 하위 이슈 자체와 공통 정책 연결은 유지합니다.


## DEC-0129 · 29기 기능별·화면별 정책서 적용 기준

- 기록일: 2026-12-15
- 결정: 29기 정책서의 확정 항목을 제품 정책과 회원 구분의 기준에 반영합니다. 정규 출석은 시작 후 1분을 경계로 코드·위치 인증과 지각 버튼을 구분합니다. 결석 보고의 일반 감점 기준은 세션 이틀 전 23:59이며, 지각·조퇴·결석은 정책서의 감점표를 따릅니다. 정산 화면은 뒤풀이 시작 1분 후부터 표시합니다.
- 근거: 사용자가 공유한 [YAPP+ 기능별·화면별 정책서 (29기)](https://app.notion.com/p/yapp-workspace/YAPP-29-4372106a0e84809abe44ef33ca01b5a1)의 2026-12-15 기준과 플랫폼별 반영 현황.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [회원·역할 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/membership-policy.md). 승인 상태별 접근, 출석 대상, 보고 마감, 알림, My, 게시판과 커뮤니티의 목표 및 기존 구현의 차이를 기록합니다.
- 적용 상태: 문서에 반영했습니다. Android 화면·상태 분기와 서버 계약의 후속 항목은 정책서와 대조해 구현해야 합니다. 이 기록으로 API가 배포되었거나 앱 동작이 변경된 것으로 보지 않습니다.
- 2026-12-16 계약 재확인: [서버 dev](https://github.com/YAPP-admin/yapp-plus-backend/blob/78dc90974e835c485a13bb1dd389b267a41d4843/APIDOC.md#앱-공통-승인-권한과-로그인-응답)의 로그인·가입 응답에 `user.reviewStatus`가 있고 업무 API의 승인 검사 및 일부 조회 예외도 구현돼 있습니다. Android의 상태 파싱·저장·복원·접근 분기는 미반영입니다. 이전 백업의 대기 회원 메인 진입 전면 차단은 현재 정책의 일부 조회 허용 범위에 맞춰 다시 연결해야 합니다. 서버 운영 배포와 실응답은 확인하지 않았습니다.
- 대체한 결정: DEC-0089의 정규 출석 종료 시각, DEC-0080의 말풍선 시작 시각, DEC-0109의 정산 화면 전환 시각을 새 기준으로 대체합니다. DEC-0127의 정산 후보 기수 필터는 유지합니다.

## DEC-0130 · 뒤풀이 정산 마감과 조회 범위

- 기록일: 2026-12-15
- 결정: 신규 정산은 서버 `settlementOpen`에 따라 투표 마감부터 허용합니다. 참석 응답은 생성 조건에 사용하지 않습니다. 29기 정책의 뒤풀이 시작 1분 후 화면 전환은 유지하고, 마감 후 전환 전에도 정산 진입점을 제공합니다. 기존 정산은 투표 마감과 무관하게 기존 권한을 적용합니다.
- 근거: 사용자 승인, [YAP-141](https://linear.app/yappplus/issue/YAP-141), [YAP-67](https://linear.app/yappplus/issue/YAP-67), [YAP-65](https://linear.app/yappplus/issue/YAP-65), [YAP-69](https://linear.app/yappplus/issue/YAP-69), [YAP-142](https://linear.app/yappplus/issue/YAP-142), [서버 v3 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/4047bd2e2994ffc91797c389eec13fc3cbe13117/APIDOC.md).
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md#커뮤니티-뒤풀이와-정산), 뒤풀이·정산 Domain 계약. Domain·Data와 My 전용 조회 범위, 화면·상태와 마감 전 오류 처리를 연결했습니다.
- 적용 상태: Domain·Data·My·화면 연결을 반영했습니다. 모의 API를 사용하는 API 36 에뮬레이터의 정산 진입·생성 흐름을 확인했습니다. 운영 API 실응답에 따른 실제 사용자 정산은 미검증입니다.
- 대체한 결정: DEC-0109의 다음 날 정산 화면 기준을 대체합니다. 29기 정책의 화면 전환 시점과 정산 작성 가능 시점을 구분합니다.


## DEC-0131 · 홈 지각·결석 판정의 이력 연결

- 기록일: 2026-12-16
- 결정: 홈 정규 세션의 지각·결석 표시는 본인 출석 이력의 해당 세션 판정을 사용합니다. 이력 조회 실패나 미확정 상태에서는 기존 일정 상태를 유지하고, 새로고침·출석 인증 완료 시 이력을 다시 확인합니다.
- 근거: [Android 이슈 #369](https://github.com/YAPP-admin/yapp-plus-android/issues/369), [선행 화면 PR #370](https://github.com/YAPP-admin/yapp-plus-android/pull/370), 사용자의 남은 브랜치 반영 요청.
- 반영: [제품 정책](https://github.com/YAPP-admin/yapp-plus-android/blob/86fe2e80d32750256843d9121b2b761f623a3f15/docs/wiki/product-policy.md), [설계 패턴](design-patterns.md#viewmodel과-요청), 홈 ViewModel·Route 및 이력 테스트.
- 적용 상태: 선행 화면에 본인 이력 조회를 연결합니다. 기기에서 서버 실응답에 따른 지각·결석 전환은 미검증입니다.
- 후속 반영 (2026-12-26): [서버 v3.1.0 계약 #324](https://github.com/YAPP-admin/yapp-plus-backend/pull/324)과 [Android 이슈 #422](https://github.com/YAPP-admin/yapp-plus-android/issues/422)에 따라 정규·팀 세션의 선택적 `attendanceDisplayStatus`를 홈 표시의 우선 판정으로 사용합니다. 기존 이력 연결은 누락·미지원 필드의 호환 경로로 유지하며 인증 흐름은 기존 서버 상태를 따릅니다. 공용 정책 HOME-01·ATT-02 참조. DTO 및 홈 상태 테스트를 추가했고, 실서비스 계정·기기 UI 검증은 수행하지 않았습니다.

## DEC-0132 · 제품 정책의 기준을 공용 정책 레포로 통합

- 기록일: 2026-12-18
- 결정: 제품 정책은 [yapp-plus-policy](https://github.com/YAPP-admin/yapp-plus-policy)를 기준으로 읽고 `.policy/`에 별도로 클론합니다. 작업 시작 시 최신화하고 필요한 기능 파일의 정책 ID·반영 상태·확인 항목을 읽습니다. Android 문서에는 제품 정책을 복사하지 않습니다.
- 근거: 사용자의 공용 정책 레포 도입 및 기존 별도 정책 제거 요청, 정책 README의 제품 레포 지침, [이슈 #382](https://github.com/YAPP-admin/yapp-plus-android/issues/382).
- 반영: 로컬 제품·회원 정책 두 문서 삭제, AGENTS.md·README·Wiki·정합성 검토 스킬의 참조 및 유지보수 절차 변경. 과거 기록은 삭제 전 커밋의 문서로 연결하고 미커밋 서버 계약 메모는 [확인 기록](server-integration-notes.md)에 보존합니다.
- 적용 상태: 정책 출처와 지침을 전환했습니다. 앱 동작과 공용 정책의 플랫폼별 반영 상태는 변경하지 않았습니다. 공용 정책 확인 SHA: `96f7493a983cb276987106d34b5ffc80da568be6`.
- 대체한 결정: DEC-0001·DEC-0002의 로컬 제품 정책 관리와 이후 제품 정책 결정의 현재 기준 지위를 대체합니다. 과거 구현·검증 이력과 Android 아키텍처·코딩 규칙은 유지합니다.

## DEC-0133 · 소모임의 실제 API 연결 범위를 개발 빌드에 구현

- 기록일: 2026-12-22
- 결정: 사용자가 승인한 회원 웹의 실제 API 연결 범위를 Android 개발 빌드에 구현합니다. 목록·참여자·활동·인증 상세·사진·댓글 조회와 좋아요·본인 글 삭제를 포함합니다. App이 이동을 소유하고 전용 `:feature:community:gathering` 모듈이 화면과 상태를 소유합니다.
- 근거: 이번 세션의 계획 승인 및 구현 요청, [#268](https://github.com/YAPP-admin/yapp-plus-android/issues/268), [YAP-257](https://linear.app/yappplus/issue/YAP-257), [서버 연결 확인 기록](server-integration-notes.md#소모임-개발-api-연결-2026-12-22), 공용 정책 COM-03·MEM-05.
- 반영: App 내비게이션·Hilt 조립, Domain·Data 계약, 전용 Feature, [모듈 구조](module-structure.md), AGENTS.md와 README.
- 적용 상태: 개발 빌드에 실제 API 어댑터를 연결합니다. Release의 준비 중 화면과 신규 인증·편집·댓글 변경의 후속 상태를 보존합니다. 검증 상태는 [검증 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-12-22-gathering-api.md)에서 확인합니다.
- 대체한 결정: DEC-0116의 준비 중 화면은 Release에 유지하고 개발 빌드의 모임 콘텐츠만 대체합니다.

## DEC-0134 · Android 플랫폼 약칭을 AN으로 통일

- 기록일: 2026-12-22
- 결정: Android 플랫폼의 약칭은 `AN`으로 쓰고, 담당 하위 이슈 제목에는 `[AN]`을 사용합니다.
- 근거: 이번 세션의 사용자 명시적 표기 수정 요청.
- 반영: [Wiki 안내](README.md), 정합성 검토 스킬과 이번 Android 작업 이슈 제목.
- 적용 상태: 현재 소모임 작업과 이후 Android 작업의 표기에 적용합니다.


## DEC-0135 · 문자열 리소스의 Designsystem 중앙화

- 기록일: 2026-12-24
- 결정: Feature 전용을 포함한 모든 수동 정의 문자열 리소스를 `:core:designsystem`에서 기능별 XML로 관리합니다. Preview 전용 문자열은 같은 모듈의 debug 리소스에 둡니다. 빌드 도구가 자동 생성하는 리소스는 생성 모듈에 유지합니다.
- 이유·근거: 사용자가 문자열 리소스를 한 모듈에서 관리하도록 명시적으로 요청했습니다.
- 반영: [모듈 구조](module-structure.md), [코딩 컨벤션](coding-conventions.md), AGENTS.md, Designsystem 문자열 XML 및 모든 기존 Feature 참조.
- 적용 상태: 게시판·소모임·홈·스플래시의 기존 문자열 정의 및 참조를 이동했습니다. 기존 문구와 리소스 키는 유지합니다.
- 대체한 결정: DEC-0116의 Feature 전용 문구를 해당 모듈에서 소유하도록 한 부분을 대체합니다.


## DEC-0136 · 홈 팀 출석 결과 안내의 iOS 동작 일치

- 기록일: 2026-12-24
- 결정: 홈의 팀 출석 결과 안내는 시작된 팀 세션의 최신 개인 출결과 사진 조회가 정상이고 활성 홈인 경우에 표시합니다. 실제 표시된 결과를 사용자·세션별 최신 사진 ID 및 개인 결과로 기록하여 재실행 후 중복 안내를 막고 사진이나 결과 변경 시 다시 안내합니다.
- 이유: 홈 복귀 시 서버에서 바뀐 결과를 놓치거나 앱 재시작 때 동일한 완료 안내가 반복되는 문제를 방지합니다.
- 근거: 사용자의 iOS 동작 일치 요청, 공용 정책 HOME-03, [iOS 결과 모델](https://github.com/YAPP-admin/yapp-plus-frontend/blob/e0c3a02c8aa555c5abae105e42f8dac48fb8546a/apps/web/src/pages/home/model/team-attendance-result.ts), [Android 이슈 #264](https://github.com/YAPP-admin/yapp-plus-android/issues/264).
- 반영: [설계 패턴](design-patterns.md#viewmodel과-요청), [모듈 구조](module-structure.md), 도메인 계약 및 DataStore 구현, 홈·approval·verification Route.
- 적용 상태: 개인 승인·결석·본인 선택 반려만 표시합니다. 홈 재진입 시 팀 세션 일정과 최신 사진을 갱신하며 실제 펼쳐진 시트만 기록합니다. 사진·URL·이름 저장이나 서버 출결 판정 변경은 하지 않습니다.
- 대체한 결정: DEC-0096의 내비게이션 상태 기반 확인 기록과 같은 팀 세션 재진입 시 조회 재사용 부분, DEC-0097의 확인 방식. 모듈 소유권은 유지합니다.


## DEC-0137 · 12월 25일 배포 대상의 홈·마이페이지 정책 정합성

- 기록일: 2026-12-25
- 근거: 사용자 승인에 따른 소모임·번개 제외 배포 전 정합성 점검, 공용 정책 HOME-01·HOME-04·MEM-01·ATT-05·MY-01 및 반영 상태 9·10·21·23·35·50.
- 적용: 사용자 프로필과 현재 활동 기수의 ID를 대조해 활동 운영진만 별도 취급하며, 실패 시 추정하지 않습니다. 홈의 출결 입력 진입점을 숨기고 서버의 출결 판정 계약은 변경하지 않습니다. 마이페이지에는 서버가 제공하는 시작/전체 세션 수를 바탕으로 진행률을 표시합니다.
- 대체: 공용 정책 HOME-04 및 이번 사용자 승인에 따라 DEC-0080의 이전 표시 시작 시각을 대체합니다.
- 참고: 실제 운영 API 배포는 Android 작업 범위 밖이며, 서버 정책 변경이 필요한 항목은 후속입니다.

## DEC-0138 · 소모임·번개 혼합 목록 조회 계약

- 기록일: 2026-12-31
- 결정: `GatheringListRepository`는 소모임·번개를 구분하는 `GatheringListItem` 목록을 반환합니다. 항목 식별에는 `GatheringListKey(type, id)`를 사용하고 기존 소모임 전용 `GatheringPage` 계약을 보존합니다. API 필터 문자열과 유형별 DTO 매핑은 Data가 소유합니다.
- 이유: 혼합 목록은 서로 다른 유형에서 같은 ID를 사용할 수 있고 카드별 날짜·정원·사진 필드도 다릅니다. 목록 계약을 먼저 준비하면서 기존 소모임 화면의 상세 이동에 번개 ID가 전달되는 것을 방지합니다.
- 근거: 사용자가 승인한 번개 구현 계획의 목록 계약 선행 요청, [Android #431](https://github.com/YAPP-admin/yapp-plus-android/issues/431), [YAP-296](https://linear.app/yappplus/issue/YAP-296), [서버 목록 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/c1ce698a3f0208bed7123ad74b09354bc8a83897/APIDOC.md#앱-모임-목록).
- 반영: [설계 패턴](design-patterns.md#소모임-공통-표시-컴포넌트), [서버 연결 기록](server-integration-notes.md#소모임번개-혼합-목록-계약-준비-2026-12-31), Domain·Data 계약·Hilt 바인딩, [Android #434](https://github.com/YAPP-admin/yapp-plus-android/issues/434)의 상태·콜백 기반 혼합 목록 UI와 Preview.
- 적용 상태: 계약·응답 매핑과 표시 UI를 구현했습니다. UI는 [Figma 전체 목록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2768-16080)·[번개 필터](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-21870)를 따릅니다. ViewModel·유형별 상세 이동 및 COM-04와 서버의 오늘 번개 노출 기준 정합성 확인은 후속입니다.
- 대체한 결정: 없음. DEC-0133의 개발 빌드 연결과 운영 공개 범위는 이 변경으로 확대하지 않습니다.

## DEC-0139 · 번개 상세·생성 Domain 계약

- 기록일: 2027-01-01
- 결정: `:domain`의 `impromptu/model`·`impromptu/repository`에 상세·참여자·생성 초안·업로드 완료 사진 예약·이미지 조회 모델과 `ImpromptuRepository`를 둡니다. 상세의 공통 표시값은 기존 `ImpromptuCard`를 재사용하고 결과는 `YappResult`로 전달합니다.
- 이유: 혼합 목록은 소모임과 번개를 구분하지만 Android의 실제 번개 상세·생성 계약은 없습니다. 사용자가 임시 안내를 통한 목록 연결 대신 실제 상세·생성의 선행 PR을 먼저 진행하도록 선택했습니다.
- 근거: [Android #436](https://github.com/YAPP-admin/yapp-plus-android/issues/436), [YAP-294](https://linear.app/yappplus/issue/YAP-294), [확인한 서버 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/c1ce698a3f0208bed7123ad74b09354bc8a83897/APIDOC.md#앱-번개-생성), COM-04·MEM-05.
- 반영: [설계 패턴](design-patterns.md#번개-상세생성의-선행-계약), Domain 계약과 [#438](https://github.com/YAPP-admin/yapp-plus-android/issues/438)의 원격 API·DTO·Repository·Hilt 등록. 입력·만료·실패를 검증하며 생성 결과 미확인 시 자동 재전송하지 않는 계약을 유지합니다.
- 적용 상태: Domain·Data와 [#441](https://github.com/YAPP-admin/yapp-plus-android/issues/441)의 번개 전용 UI 모듈·상세 표시 컴포넌트를 준비했습니다. 참여자 기수 표시는 UI 입력을 준비했으며 실제 API 필드 보완이 필요합니다. 상태·콜백 기반 상세 화면·대표 사진 슬롯·고정 버튼·생성 폼 UI를 준비했습니다. 혼합 목록·실제 화면 Feature 연결은 후속입니다. [#445](https://github.com/YAPP-admin/yapp-plus-android/issues/445)에서 참여·취소의 별도 Repository·실패 계약과 공유 생성 입력 검증을 추가합니다. Data는 참여·취소의 인증 API·204 응답·오류 매핑과 Hilt를 연결하고 생성 전에 공유 입력 규칙을 적용합니다. Feature 소비는 후속입니다. 수정·삭제·추가 모집·후기 구현과 운영 공개는 이 계약으로 확대하지 않습니다.
- 대체한 결정: 없음. DEC-0138의 혼합 목록 계약은 유지합니다.
