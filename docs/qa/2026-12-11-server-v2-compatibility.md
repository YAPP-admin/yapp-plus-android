# 서버 v2.0.0 후보와 Android 정합성

- 기준일: 2026-12-11 (Asia/Seoul)
- 서버: 운영 `79b00685a9d47337cd3d52ea36e724021480afd3` → 후보 `dd2fcaad56c8b55f079aad49d2bb28876942c3c5`.
- Android: 최신 develop `082b4a52`, 작업 브랜치 `codex/feature-361-server-v2`. 원본의 미커밋 QA 문서 수정은 별도 작업 트리로 보존했다.
- 이슈: [Android #361](https://github.com/YAPP-admin/yapp-plus-android/issues/361), [YAP-98](https://linear.app/yappplus/issue/YAP-98) → 공통 부모 [YAP-96](https://linear.app/yappplus/issue/YAP-96).

## 계약 대조와 반영 범위

| 서버 변경 | Android 확인·반영 |
| --- | --- |
| #265 출석 이력 상세 배열 | 기존 Response가 legacy 필드 없이 `attendanceDetails`를 읽고 두 결과를 보존한다. 일반/무단·1/3시간 UI 매핑과 legacy 호환이 이미 있다. 공지 예시의 복수 상세와 legacy 필드 부재 회귀 테스트를 추가했다. |
| #263 본인 프로필 nullable team | 기존 DTO·Domain·My가 팀과 null을 처리하며 기존 API 테스트로 검증한다. |
| #267 팀 사진 승인 푸시 | `GENERAL`·`HOME`의 기존 홈 이동을 유지한다. 서버의 수신자 확정·실제 FCM 전송은 서버 범위다. |
| #268 statusChangedAt | 기존 상세 GET·본인 납부 응답·상태 갱신·서울 날짜 표시를 유지한다. PAID이면서 시각이 있을 때만 날짜를 표시한다. |
| #275 nullable recipientId·전체 후보 | 전용 Candidate DTO가 `userId`를 읽으므로 nullable recipientId를 디코딩하지 않는다. 커서 없이 전체 후보를 조회하고 `userId`로 선택·수정 복원, `recipientUserIds`로 생성·수정한다. 기존 API 테스트에 미초대 null·초대 ID와 다른 userId가 있다. 정산 생성 UI 테스트의 구 계약 fixture·자동 선택 가정을 수정해 미초대 후보 userId=131을 직접 선택하고 요청에 recipientUserIds=[131]이 전송되는지 확인한다. Wiki의 참석자 한정 설명을 현재 계약으로 정정했다. |
| #277 전체 기수 API | 신규 선택 화면·사용처가 Android에 없고 사용자 공지에도 화면 연결 요구가 없다. 기존 현재 기수 일정·My 프로필 조회를 유지한다. 화면·선택 상태·미사용 Repository는 추가하지 않는다. |
| #281 최소 빌드 API | 공개 client → DataSource → Repository → Domain 비교 → SplashViewModel → Figma 안내 → App 스토어 이동으로 연결했다. 0·동일·초과·실패는 진입하고 기준 미만만 차단한다. 조회 5초 초과는 실패와 같은 처리다. |
| FCM 환경, 어드민 분류, CORS, 배포·작업 규칙 | 서버·브라우저·운영 설정의 변경으로 Android API·UI 수정 대상이 없다. |

## 원본과 확인 한계

- [후보 APIDOC](https://github.com/YAPP-admin/yapp-plus-backend/blob/dd2fcaad56c8b55f079aad49d2bb28876942c3c5/APIDOC.md)와 [#281 구현·테스트](https://github.com/YAPP-admin/yapp-plus-backend/pull/281/files), YAP-96의 전체 요구사항을 확인했다. 지정된 후보를 기준으로 하며 운영 배포 여부를 추정하지 않는다.
- [Figma 업데이트 안내](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2775-15459): 272×173, 제목·본문·단일 `업데이트하기`, 20 모서리와 40 높이 버튼. 기존 CompactConfirmation 다이얼로그를 재사용한다. 디자인 원본을 조회·렌더링했고 편집하지 않았다.
- [Notion 정책 원본](https://app.notion.com/p/yapp-workspace/2026-3fa2106a0e84800f9abfef181b090892)은 연결 도구가 object_not_found를 반환해 확인하지 못했다. 이번 업데이트 조건·실패 계약은 사용자가 지정한 서버 공지와 YAP-96을 근거로 적용했다.
- iOS 저장소 `main`의 소스 검색에서는 `minimumBuildVersion` 적용을 찾지 못했다. iOS의 전체 시작 흐름·설치 빌드·배포 준비는 미검증이며 이 작업은 Android만 변경한다.

## 후속 PR 순서

사용자의 커밋·영역별 PR 요청과 이번 작업의 stacked Draft PR 명시 승인에 따라 아래 순서로 분리한다. 첫 PR은 develop, 후속 PR은 직전 작업 브랜치를 대상으로 하며 각 PR은 한 영역·추가+삭제 800줄 이하로 유지한다. 병합은 요청 범위에 포함하지 않는다. 선행 PR 병합 시 후속 대상과 diff를 다시 확인한다.

1. domain: 최소 빌드 모델·비교 규칙·Repository 계약·경계값 테스트.
2. data: 공개 조회 DTO·DataSource·Repository·DI·계약 테스트와 기존 출결 회귀 테스트.
3. UI/UX: Splash 업데이트 안내·문구·Preview. 공통 다이얼로그를 재사용한다. 이 표현 자체는 독립적이나 기능 연결의 단일 선행 기준을 위해 승인된 stack에 포함한다.
4. feat: Splash 요청·세션 복원 순서, App 빌드 번호 주입·스토어 콜백, ViewModel·기기 테스트, Wiki·검증 기록.

## 배포 순서

- 새 Android는 기존 출석 단일 필드와 새 상세 배열을 모두 읽는다. 구버전 앱은 새 배열을 처리하지 못할 수 있으므로 양쪽 앱의 호환 버전을 먼저 배포·확인한 뒤 서버의 출석 필드 제거를 운영 반영한다.
- 새 최소 빌드 판정이 없는 기존 앱에는 서버의 최소값 상향만으로 업데이트 안내를 띄울 수 없다.
- Android·iOS 초기 최소값 0을 유지하고, 판정 기능이 포함된 각 플랫폼 빌드가 스토어에서 실제 다운로드 가능함을 확인한 뒤 기준을 올린다. 서버 운영 기준은 이번 작업에서 변경하지 않았다.

## 검증

- `./gradlew :app:assembleDebug :app:lintDebug` 성공. 새 API·Hilt·Feature 연결과 Android lint를 확인했다.
- `./gradlew ktlintCheck :domain:test :data:testDebugUnitTest :feature:splash:testDebugUnitTest --continue` 성공. 첫 검사에서 발견한 새 파일의 체이닝·멀티라인 서식은 수정했다.
- `./gradlew :app:assembleDebugAndroidTest :feature:my:testDebugUnitTest :feature:community:settlement:testDebugUnitTest :feature:home:notification:testDebugUnitTest` 성공. 전체 실행한 단위 테스트 151개: Domain 26, Data 99, Splash 6, My 14, Settlement 4, Notification 2; 실패·오류 0.
- 정산 fixture 보완 뒤 `./gradlew :app:assembleDebugAndroidTest :app:ktlintCheck` 성공. 미초대 null recipientId를 선택해 recipientUserIds를 전송하는 회귀 검증을 추가했다.
- API 36 Android 에뮬레이터(sdk_gphone64_arm64, 1080×2400, 420dpi)에 작업 트리 Debug APK를 설치해 UI/Intent 테스트 7개 통과: 업데이트 안내의 뒤로 가기 차단·업데이트 콜백 후 차단 유지, 운영 스토어 URI·브라우저 대체·처리 앱 없음, 팀 사진 승인 홈 이동, My 팀·복수 출결, 미초대 회원 정산 생성, 투표·송금 변경.
- 첫 기기 실행은 snapshot 기반 소프트웨어 GPU 환경의 Launcher/System UI ANR에 가려 업데이트 테스트가 실패했다. cold boot와 host GPU로 재기동한 최종 실행은 `OK (7 tests)`다. 정산 생성 테스트의 기존 구 계약 fixture 실패도 수정 후 통과했다.
- `python3 scripts/check_wiki.py`, `git diff --check` 성공. DTO·Domain 경계, 취소 전파, 실패 시 진입 허용, 세션 복원 순서, 기존 선택·요청 ID와 diff를 검토했다.
- 기기 테스트는 모의 서버 응답을 사용한다. 운영 배포·실제 Play 스토어 다운로드·FCM 전달·iOS 실행은 미검증이다. Figma와 설치 화면의 정밀 픽셀 대조는 수행하지 않았다.
