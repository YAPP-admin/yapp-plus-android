# 정산할 사람 화면 모듈 분리 및 독립 화면 전환 계획

기존에 `SettlementCandidates` 다이얼로그로 동작하던 '정산할 사람' 화면을 별도 Gradle 모듈로 분리하고, 다이얼로그가 아닌 독립된 정식 화면(Screen Route)으로 전환하여 상태바 색상 불일치 문제를 해결하고 유지보수성을 높입니다.

## User Review Required

> [!IMPORTANT]
> 새 모듈 명칭으로 `:feature:community:settlement:candidates`를 제안합니다. 기존 `:feature:community:settlement` 하위 모듈로 위치하여 정산 관련 책임을 응집시킵니다.

## Proposed Changes

### Gradle 설정 및 모듈 추가
#### [NEW] [build.gradle.kts](file:///Users/jeongchanho/Documents/Android/YappAttendance/feature/community/settlement/candidates/build.gradle.kts)
- 새 모듈 빌드 설정 (Android Library, Compose, Hilt 등 공통 convention plugin 적용)
#### [MODIFY] [settings.gradle.kts](file:///Users/jeongchanho/Documents/Android/YappAttendance/settings.gradle.kts)
- 새 모듈 `:feature:community:settlement:candidates` 등록

### `:feature:community:settlement:candidates` 모듈 구현
#### [NEW] [SettlementCandidatesRoute.kt](file:///Users/jeongchanho/Documents/Android/YappAttendance/feature/community/settlement/candidates/src/main/java/com/yapp/plus/feature/community/settlement/candidates/SettlementCandidatesRoute.kt)
- 독립된 Screen Route 및 UI 구현 (다이얼로그 제거, 정식 상태바/인셋 적용)

### 기존 모듈 연동 수정
#### [MODIFY] [SettlementEditorRoute.kt](file:///Users/jeongchanho/Documents/Android/YappAttendance/feature/community/settlement/src/main/java/com/yapp/plus/feature/community/settlement/SettlementEditorRoute.kt)
- 다이얼로그 호출부 제거 및 새 화면/네비게이션 연동

## Verification Plan

### Automated Tests
- `./gradlew :feature:community:settlement:candidates:assembleDebug`
- `./gradlew :app:assembleDebug :app:lintDebug`
- `./gradlew ktlintCheck`

### Manual Verification
- 앱을 실행하여 정산하기 화면에서 '정산할 사람'을 터치했을 때 독립된 화면으로 전환되는지 확인
- 상태바 색상이 다른 화면들과 일치하는지 확인
