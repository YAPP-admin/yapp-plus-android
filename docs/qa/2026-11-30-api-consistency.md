# 최신 iOS·서버와 Android 정합성

## 비교 기준

- Android: `origin/develop` `a5acd17638bb49050d1f5a6f963b79551ff3794d` 기반 `fix/315-api-consistency`.
- iOS 셸·회원 웹: 사용자 확인 저장소 [yapp-plus-frontend main e361b49](https://github.com/YAPP-admin/yapp-plus-frontend/tree/e361b49205503c8067a197ef3b61fb6e84603ae1). `yappu-world-ios`는 이번 작업 기준에서 제외한다.
- 서버: [dev 04309b9](https://github.com/YAPP-admin/yapp-plus-backend/tree/04309b992259ced3ab064559e4eabb20688105fd). APIDOC과 실제 사용자 Controller·응답 모델을 대조했다. 운영·개발 배포 상태를 확인한 것은 아니다.
- 디자인: [보고 선택 652:5401](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=652-5401)의 원본 코드·스크린샷 확인. 프레임의 Radio는 기존 확정된 Checkmark 요청과 구분했다. 기존 공통 Select Box·Textarea·장소 행을 재사용했다.
- Notion 프로젝트 원문은 연결 도구에서 `404 object_not_found`였다. 기존 승인 Wiki와 사용자 요청, 확인된 API·iOS 동작을 근거로 작업했고 새 출석 점수 정책을 추정하지 않았다.
- 이슈: [#315](https://github.com/YAPP-admin/yapp-plus-android/issues/315). 원래 checkout의 미완료 디자인 수정은 보존했다.

## 변경과 판정

| 영역 | 확인한 차이 | 반영 |
| --- | --- | --- |
| 사전 보고 사유 | Android 1자·UTF-16 30자·trim, 서버/iOS 2~30 코드포인트·원문 | Domain 검증, 입력 자르기·카운터·전송 수정. NUL·단독 surrogate 차단 |
| 기존 보고 | Android는 항상 신규 POST, iOS는 조회 후 POST/PUT | 기존 ID·유형·사유 복원 후 전체 교체. 조회 실패를 미제출로 취급하지 않음 |
| 복수 보고 | Android 단건, 서버/iOS 지각+조퇴 | 체크박스 의미와 복수 선택 연결. 결석 단독·선택 해제. 제출 중 중복 입력 차단 |
| 보고 오류 | 이미 존재/수정 대상 없음이 일반 오류 | 코드별 다시 열기 안내, 입력 보존 |
| 홈 TEAM 상태 | 새 ABSENT/REJECTED에서 enum 파싱 실패 | Domain·UI 매핑과 개인 결석 결과 연결 |
| 사진 제출 | Android가 상태·당일 시각만으로 추정 | 서버 canSubmitTeamPhoto와 종료 날짜·시각을 함께 확인 |
| 세션 종료 | endDate 무시, 자정 이후 세션을 과거로 표시 | DTO→Domain→UI 전달, KST 종료 일시 판정, 구버전은 시작일로 대체 |
| 알림 | HOME은 이동 누락, 일반 푸시는 대상 미전달 | HOME·NOTIFICATION_LIST를 인증 복원 후 처리. 기존 공지·일정·정산 유지 |
| 인증 만료 | refresh 거절로 토큰이 삭제돼도 App은 로그인 상태 유지 | 저장 성공 뒤 세션 존재 Flow 발행, App 관찰로 로그인 복귀 |
| 지도 | iOS의 기존 장소 행 검색 이동 누락 | 주소·유효 좌표가 있을 때 동일 HTTPS 카카오맵 검색. 실패 안내·홈 유지 |
| 팀 결과 안내 | iOS는 고정 사유·계정별 기기 기록·지난 결과 자동 안내 | 사용자가 현재 Android 방식을 유지하도록 확정. 서버 사유·기존 메인 범위 기록 유지 |

공통 인증·가입·프로필·공지·출석 점수/이력·팀 사진 업로드·기기 등록 API 경로와 기존 매핑을 점검했다. 플랫폼별 Google/Apple 제공자 차이와 Android 시스템 권한 흐름은 플랫폼 구현 범위다. 커뮤니티 숨김 정책은 기존 결정을 유지한다.

서버는 홈 세션을 달력 주 밖의 가까운 미래에서도 선택한다. iOS `current-week-schema.ts`에는 여전히 주 안 세션만 허용하는 검증이 있어 서버와 다르다. Android에는 이 제한을 추가하지 않았다. iOS의 생성 상태 타입에도 새 ABSENT/REJECTED가 빠져 있어 이번 작업은 서버의 실제 enum을 우선했다. 다른 저장소는 수정하지 않았다.

## 검증

아래 191건·UI 결과는 최초 통합본의 실행 이력입니다. PR 분리 후 각 단계의 소스로 빌드·lint·관련 테스트를 다시 확인했습니다. 마지막 기능 연결 브랜치에서 `ktlintCheck test :domain:build assembleDebug lintDebug`를 통과했고 전체 단위 테스트 241건(실패·건너뜀 0)을 확인했습니다.

- `./gradlew :domain:build assembleDebug lintDebug` 및 관련 단위 테스트 통과. Domain 10·Data 77·Network 24·Core UI 7·Home 29·Schedule 7·Team 12·App 25, 합계 191건 실패 없음.
- Designsystem 라이브러리·App의 Debug 빌드·lint 통과. 지도·홈 이동의 최종 변경 후 App 빌드·lint와 Home 29건을 다시 통과했다.
- 보고 복수 선택·외부 카운터·기존 탈퇴 표현 UI 4건을 API 36 에뮬레이터와 연결된 API 37 기기에서 각각 통과했다. 마지막 홈 알림 이동/기존 Main 확인 기록 보존 1건은 에뮬레이터에서 통과했다.
- HOME/일반 알림함 목적지·잘못된 세션 ID 차단 instrumentation 1건 통과. 첫 직접 실행은 APK 재설치 직후 에뮬레이터 시작 ANR로 종료됐고 재실행에서 통과했다. UI·푸시 고유 테스트는 합계 6건이다.
- ktlint format, `python3 scripts/check_wiki.py`, `git diff --check` 통과. 초기 새 TEAM enum과 지도 주소 전달의 기존 테스트 기대값 차이는 반영 후 재검증했다.

단위·모의 UI 검증은 실제 계정·서버 제출이나 푸시 전송의 E2E를 대체하지 않는다. 카카오맵 설치/미설치 앱 전환과 서버 제출·수정·반려 후 재업로드의 실제 계정 검증은 미실행이다.

## 후속 제출 구성

사용자가 이번 작업에 한해 연결된 PR 생성을 승인했습니다. 공통 UI 준비 → Domain → Data → 화면 표현 → 기능 연결 순서로 이전 브랜치를 대상으로 제출하며 각 PR은 영역 하나·800줄 이하를 지킵니다. 일반적인 후속 PR 정책은 변경하지 않습니다. 병합은 요청 범위에 포함되지 않습니다.

작업 diff: 79개 파일, +899/-74, 합계 973줄. 이 값은 전체 통합 diff이며 각 연결 PR은 별도로 800줄 이하를 검사한다.

## 연결 PR의 적용 순서

1. [공통 UI 계약 준비 #316](https://github.com/YAPP-admin/yapp-plus-android/pull/316): 기본 화면을 유지하며 확장 입력과 enum 호환 분기 준비.
2. [Domain 계약 #317](https://github.com/YAPP-admin/yapp-plus-android/pull/317): 보고·세션·알림·인증 계약과 원문 검증. 기존 구현의 새 메서드는 기본 미지원 예외를 사용하며 다음 Data PR이 실제 구현을 제공.
3. [Data 구현 #318](https://github.com/YAPP-admin/yapp-plus-android/pull/318): API 어댑터와 매핑, 세션 존재 상태 발행.
4. [화면 표현 #319](https://github.com/YAPP-admin/yapp-plus-android/pull/319): 선택 집합을 받는 UI·지도·알림 표현. [복수 선택 캡처](2026-11-30-api-consistency/report-multiple-types.png)는 이 PR의 컴포넌트 UI 테스트 결과.
5. 기능 연결: `fix/315-consistency-flow`에서 기존 보고 조회·수정, 복수 선택, 홈 이동과 로그인 복귀를 연결하고 적용 상태를 완료로 갱신. 마지막 브랜치에서 홈 이동 1건·푸시 목적지 1건도 다시 통과했으며 화면 4건과 합쳐 UI·푸시 고유 테스트 6건을 확인.

선행 병합 후 다음 PR의 base를 최신 develop으로 재지정하고 실제 diff·검사를 다시 확인해야 합니다. main의 필수 `PR policy` 규칙을 조회했으며 현재 develop에는 적용된 ruleset이 없음을 확인했습니다. 저장소 보호 설정은 이번 작업에서 변경하지 않았습니다.
