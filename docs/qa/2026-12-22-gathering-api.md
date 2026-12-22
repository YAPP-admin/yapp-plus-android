# 소모임 개발 API 연결 검증

## 작업 범위와 기준

- 작업: [Android #268](https://github.com/YAPP-admin/yapp-plus-android/issues/268), 동기화된 Android 담당 [YAP-257](https://linear.app/yappplus/issue/YAP-257). 공통 연동 요구사항 YAP-220 아래에서 관리합니다.
- Android 기준: 최신 `develop@1c31b55ac87065cb9baea2798c09c98e05a8c94d`의 전용 worktree, `feature/268-gathering-app-integration`. 원본 작업 트리의 기존 미커밋 Wiki 변경은 보존했습니다.
- Backend: `dev@4251cdb257b29f572e783507efdbbc6acba4e298`의 APIDOC 및 개발 서버 OpenAPI. 실사용자의 인증 요청·데이터 변경은 수행하지 않습니다.
- Frontend: `main@8c06d64213529e2940b5fdc3f9f943646000b665`, 실제 연동 PR #879·#883·#885·#889·#890·#891·#893. #892는 수정용 업로드 준비만 해당합니다.
- 공용 정책: `96f7493a983cb276987106d34b5ffc80da568be6`, COM-03·MEM-05. 정책 변경 PR #5는 미병합 상태를 유지합니다. 개발 서버의 열람 범위와 정책의 대상 문구 차이는 개발 범위 승인으로 다루며 운영 공개로 확대하지 않습니다.
- 노션: 이전 검토에서 정책 원문 두 페이지를 연결 계정으로 열 수 없었습니다. 공용 정책과 확인된 서버·Figma 및 사용자 승인 범위로 구현했습니다.

## 화면 근거

- [목록 1792:40688](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40688)
- [참여자 1792:40707](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40707)
- [주차·활동 1792:40733](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40733)
- [글 상세·댓글 1792:40846](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40846)

각 프레임의 design context와 스크린샷을 열어 확인했습니다. 사용자 데이터 이미지는 서버 값으로 처리하고 공통 아바타·헤더·탭·버튼·확인창을 재사용했습니다. 새 정적 아이콘은 Figma 원본 SVG와 완성된 도장 컴포넌트의 PNG export를 로컬 리소스로 저장합니다.

## 구현과 경계

- Domain 모델·Repository → DataSource·HTTP·DTO 매핑 → 전용 Feature 상태/화면 → App 조립 순서입니다.
- 목록·활동·댓글은 커서와 서버 순서를 유지하고 ID 중복을 제거합니다. 추가 조회 실패 시 기존 데이터와 재시도 커서를 보존하며 순환 커서는 중단합니다.
- 좋아요는 중복 입력을 차단하고 성공 응답으로 상태·수를 반영합니다. 실패하면 이전 상태를 보존합니다.
- 본인 ID와 현재 활동 작성 권한이 확인된 경우에만 삭제 동작을 제공합니다. 서버 성공 후 상세를 제거하고 복귀 화면에서 활동·주차 상태를 다시 읽습니다.
- 사진은 별도 Coil 요청으로 캐시하지 않습니다. 만료·로드 실패는 상세를 한 번 재조회한 후 수동 재시도를 제공합니다.
- 댓글 조회 오류는 상세와 독립적으로 표시하고 재시도합니다. 승인 거절 시 이전 콘텐츠를 숨깁니다.
- App의 Debug 분기만 모임 콘텐츠와 상세 경로를 등록합니다. Release는 기존 준비 중 화면입니다.

## 검증

- `./gradlew ktlintCheck :domain:build assembleDebug lintDebug :app:assembleDebugAndroidTest :data:testDebugUnitTest :feature:community:gathering:testDebugUnitTest :app:compileReleaseKotlin` 통과.
- Data 단위 테스트 전체 121건 통과. 이 작업의 신규 API 계약·매핑 테스트 17건 포함.
- Gathering 단위 테스트 23건 통과. 페이지 중복·반복 커서·새로고침 시 커서 체인 초기화·필터 복원·취소된 이전 요청·권한 거절·중복 좋아요/삭제·마지막 글 삭제·사진 재조회 경계를 검증했습니다. (state 6 / read 7 / post 10)
- API 36 전용 에뮬레이터 `medium_phone`, 1080×2400px, density 420에서 설치 Debug 앱의 Compose UI 테스트 4건 통과. 목록 진입·필터, 참여자/활동 탭·비활성 등록, 삭제 확인 취소/확정, 댓글 오류의 독립 재시도를 확인했습니다. 실제 연결된 개인 기기는 조작하지 않았습니다.
- 컴포넌트별 debug Preview 15개를 추가하고 Debug 컴파일로 확인했습니다.
- `python3 scripts/check_wiki.py`, `git diff --check`, 공용 정책의 `node scripts/check-policy.mjs` 통과.
- 전체 lint를 실행하며 Kotlin PSI 분석기 내부 오류가 한 번 발생했으나, 소스가 안정된 뒤 동일한 전체 `lintDebug`를 다시 실행해 통과했습니다. 검사 제외나 baseline 추가는 하지 않았습니다.
- UI 테스트는 최종 테스트 APK를 다시 설치한 뒤 4건 모두 재실행해 통과했습니다. 테스트용 상태를 주입했습니다. API 어댑터는 MockEngine으로 확인했으며 실제 개발 서버 데이터 변경은 수행하지 않았습니다.

## 남은 범위

- 신규 인증 등록·신규 업로드·편집 저장·댓글 작성/수정/삭제·번개·운영 공개는 이번 범위가 아닙니다.
- YAP-242의 대표 이미지 URL, YAP-252의 활동 목록 미리보기 URL, YAP-250의 참여자 상세 모집 상태는 후속입니다. 저장 참조를 URL로 추측하거나 미확인 모집 상태를 만들지 않습니다.
- 실제 개발 계정으로 서버 데이터 조회·좋아요·삭제·사진 URL 만료를 검증하는 E2E와 운영 서버의 기능 공개는 미검증입니다.
- 에뮬레이터 UI 검증은 테스트 상태를 주입한 설치 앱 화면입니다. 실제 API 실응답이나 Figma Desktop과 실제 계정의 전 상태를 대조한 디자인 QA와 구분합니다.

## 최종 연결과 PR 분리

- 선행 #384·#385·#386 이후 #387(Data 679줄), #388(공통 UI 237줄), #389(상태 계약 166줄), #390(목록·공통 UI 548줄), #391(조회 상태 529줄), #392(상세 UI 692줄), #393(글 상태 510줄)을 각각 검사 성공 후 병합했습니다. 모든 PR은 한 개발 영역과 추가·삭제 합계 800줄 이하를 지켰습니다.
- 최종 연결은 `develop@1c31b55a`에서 Route·App 진입점·Debug 노출·Release 준비 화면과 화면 테스트를 묶은 feat 영역입니다. 신규 등록·편집·댓글 변경과 운영 공개는 포함하지 않습니다.
- 최종 UI 테스트는 새 테스트 APK로 다시 설치해 4건 모두 재실행하여 통과했습니다. 첫 목록 캡처가 화면 합성 전에 촬영된 것을 확인해 화면 표시 검증과 네이티브 유휴 대기를 추가했고, 아래 최종 캡처의 실제 표시를 확인했습니다. 실제 계정의 서버 데이터 변경은 수행하지 않습니다.
- 기존 AppNavHostTest의 로그인 복원·중복 전진·중복 뒤로 가기·전체 백 스택 복원 4건도 통과했습니다. 최종 설치 검증은 소모임 4건과 내비게이션 4건으로 총 8건입니다.
- 원래 작업 트리의 미커밋 Wiki 변경과 초기 통합 worktree는 보존했습니다. 자동 cleanup은 특수 파일·프로세스와 이후 상태 토큰 불일치로 중단됐고 강제 삭제하지 않았습니다.

<img src="images/gathering-list-verified.png" width="300" />
<img src="images/gathering-participants-verified.png" width="300" />
<img src="images/gathering-activity-verified.png" width="300" />
<img src="images/gathering-delete-verified.png" width="300" />
