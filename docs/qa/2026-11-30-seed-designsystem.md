# SEED 디자인시스템 공통화 · 2026-11-30

[이슈 #311](https://github.com/YAPP-admin/yapp-plus-android/issues/311). 사용자 승인에 따라 입력·선택 공통화, 토큰·라이트 테마 정비, 나머지 컴포넌트의 명세 대조를 진행했다. 이 문서는 분리 전 로컬 통합 구현·검증 기록이다. 선행 [PR #310](https://github.com/YAPP-admin/yapp-plus-android/pull/310)은 병합됐으며 해당 571줄은 SEED PR에 포함하지 않는다. 각 PR의 적용 범위·독립 검증 결과는 PR 본문과 Wiki 현황을 따른다.

## 근거와 범위

- Figma Desktop을 computer use로 직접 확인했다. `YAPP+` → `ㄴ UI`, 보고 사유 `652-5653`, Textarea 인스턴스 `1797-18685`: 337×94, padding 16/14, radius 12와 외부 카운터를 재확인했다. 선택 표시는 디자이너의 최종 Checkmark 요청을 따른다.
- [Textarea 본문](https://seed-design.io/components/text-input)은 자동 높이의 최소값을 95px로 적지만, [공식 Rootage 원본](https://github.com/daangn/seed-design/blob/5384a6aac818099539d4d50c6fde053f02ce3b0c/packages/rootage/components/text-input.yaml)은 Large 94·Medium 82이다. Figma와 일치하는 원본 값을 적용했다.
- [Field](https://github.com/daangn/seed-design/blob/5384a6aac818099539d4d50c6fde053f02ce3b0c/packages/rootage/components/field.yaml), [Select Box](https://github.com/daangn/seed-design/blob/5384a6aac818099539d4d50c6fde053f02ce3b0c/packages/rootage/components/select-box.yaml), [색상](https://github.com/daangn/seed-design/blob/5384a6aac818099539d4d50c6fde053f02ce3b0c/packages/rootage/color.yaml)을 근거로 사용했다. 공식 사이트의 `/rootage/components/*.json`은 도구에서 열리지 않아 공식 저장소의 원본을 확인했다.
- 잠금 해제 후 로컬 Figma에서 `Textarea → footer → character-count / max-character-count`를 추가 확인했다. 두 텍스트는 `scale/t4-regular · 14/19`, 현재 값은 `fg/neutral #1A1C20`, 최대값은 `fg/neutral-subtle #868B94`다. Footer는 가로 2·세로 0 여백, 우측 정렬·19 높이이며 입력란과의 간격은 8이다. 입력 94 + 간격 8 + Footer 19 = 그룹 121이며 구현과 일치한다.
- [보고 선택 Home 2231-11513](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2231-11513)의 선택·미선택 항목은 이전 `list-radio`다. 선택 항목은 높이 50·radius 10·가로 18/세로 12 여백이며 라디오 모양이 남아 있다. [최종 Checkmark 요청](https://discord.com/channels/1017275030180212916/1575141225298796634/threads/1576597121686306916)에 따라 앱의 SEED Select Box를 유지하고, 이 프레임은 최종 요청 미반영으로 기록한다.
- 확인 당시 Figma에 재연결 안내가 표시돼 로컬에 열린 문서를 기준으로 판정했다. 이번에 확인한 Footer의 잠금 사유는 해소됐으며, 미탐색 화면·오류·비활성 등 나머지 Figma 상태는 미검증이다.
- Pretendard JP·보고 단일 유형 API·30자 필수 사유 정책은 유지한다. 실제 보고·출석·탈퇴·공지 읽음 등록은 실행하지 않는다.

## 구현

| 대상 | 반영 |
| --- | --- |
| Field·Footer | 레이블·입력 슬롯·외부 도움말/오류/카운터 분리. 오류 우선, invalid 카운터 위험 색. t4 Regular와 좌우 2dp 여백 |
| Textarea | 이전 150dp 고정/내부 카운터를 대체. Large 94·Medium 82, 최소 3줄·자동 성장, 포커스/오류 2dp, disabled/readonly 배경 |
| Select Box | 공용 Checkmark·텍스트·설명, 선택/미선택/비활성/눌림. 전체 터치 대상, 기본 Checkbox와 홈의 단일 선택 semantics 구분 |
| Home | 화면 전용 그리기를 공통 UI 호출로 교체. 보고 도메인과 검증은 Feature·Domain에 유지 |
| 토큰·메트릭 | SEED 간격·모서리 스케일 추가. 공통 Button/Input 메트릭은 값 보존 후 토큰 참조로 전환 |
| 색상·라이트 테마 | 중립·브랜드·위험 색의 중복 리터럴을 역할 별칭으로 연결. Material 라이트 팔레트와 연결하고 dynamicColor 기본값을 false로 설정 |

## 나머지 컴포넌트의 명세 대조

아래는 코드와 공식 명세의 대조이며 모든 설치 앱 상태의 시각적 통과 판정이 아니다. 화면에 필요한 상태를 확인한 뒤 단계별로 적용한다.

| 컴포넌트 | 현재 구현과 판정 | 후속 확인 |
| --- | --- | --- |
| [Action Button](https://seed-design.io/components/action-button) | BrandAction의 회색 비활성·위험 Dialog 버튼은 반영. 기본/기존 변형의 색·크기는 혼재하고 loading·pressed 공통 API가 없음 | YAPP Figma의 변형별 대응과 로딩·눌림 상태. 기존 기본값의 일괄 교체는 보류 |
| [Alert Dialog](https://seed-design.io/components/alert-dialog) | 가로/세로 행동과 Critical 표현 지원. 배치는 호출부가 정하며 공식의 긴 레이블 자동 배치 전환은 없음 | 긴 문구·큰 글자에서 자동 배치와 모든 Dialog 변형 |
| [Bottom Sheet](https://seed-design.io/components/bottom-sheet) | 핸들·제목·본문·행동과 Home 변형 제공 | 닫기 슬롯·눌림·드래그·키보드·안전 영역 전체 상태의 SEED 대응 |
| [Snackbar](https://seed-design.io/components/snackbar) | Home Snackbar·액션은 있음. 현재 Default/Error의 Toast API는 공식 Default/Positive/Critical 구조와 다름 | 상태별 의미·색, 긴 문구·여러 줄 액션과 inset |
| [Chip](https://seed-design.io/components/chip) | 현재 YappChip은 클릭·선택 API가 없는 표시용 컴포넌트 | Badge와 선택 Chip의 역할 분류. 비활성·눌림·선택 Chip은 별도 |
| Dropdown | 현재 제품 화면 호출부는 없고 이전 선택 메뉴 구현이 남음 | [Select](https://seed-design.io/components/select)·Input Button·Menu Sheet 중 실제 사용 패턴 확인 |
| [Bottom Navigation 원본](https://github.com/daangn/seed-design/blob/5384a6aac818099539d4d50c6fde053f02ce3b0c/docs/content/components/bottom-navigation.mdx) | 현재 4개 탭과 색상 기반 선택 표현. 공통 API에 비활성·Badge가 없고 480dp 최대 폭과 글꼴 배율 제한은 적용되지 않음 | YAPP Figma의 넓은 화면·큰 글자·알림 표시 대응. SEED의 플랫폼별 예외를 YAPP 정책으로 자동 적용하지 않음 |
| [단일 줄 Text Input](https://seed-design.io/components/text-input) | 기존 Large 48dp·radius 10, Auth 54dp·Form 52dp 변형을 유지. SEED Large 52·Medium 40과 혼재 | 기존 Figma의 Auth 54dp 등 제품별 변형을 확인한 뒤 기본 변형 매핑 |
| Typography | t 스케일 일부는 이미 일치. 기존 display/body/label 스타일도 유지 | 공식 시스템 글꼴 권장과 YAPP Pretendard JP의 의도된 차이, 남은 스타일 매핑 |
| 입력·선택의 나머지 속성 | Field의 기존 required 배지 옵션, Select의 Checkmark·단일 열만 지원 | Header의 전체 requirement 표기, Radiomark·None·다중 열·축소/전환 모션 |

## 분리 전 통합 검증

- 개별 Preview는 Core `SeedInputPreviews.kt`, `SelectBoxPreview.kt`와 기존 Home 보고 Preview에서 확인한다.
- 통합 빌드: `:core:designsystem:assembleDebug`, `:core:designsystem:lintDebug`, `:app:assembleDebug`, `:app:lintDebug`, `:app:assembleDebugAndroidTest` 통과. lint 오류 0개이며 기존 경고는 Core 15개·App 42개이다. 새 Footer의 Modifier 매개변수 경고를 수정했다.
- `:core:designsystem:ktlintCheck`, `:feature:main:home:ktlintCheck`, `:app:ktlintAndroidTestSourceSetCheck` 통과. Home 단위 테스트 26개 통과. Wiki 검사와 `git diff --check` 통과.
- API 36 에뮬레이터 `Ramap_Signup_Test`, 1080×2400·420dpi·기본 글자 배율에서 최종 UI 테스트 **11개 통과**: 기존 QA 4개, Field 2개, Select Box 2개, 라이트 테마 1개, 기존 NoRipple 2개. Field는 오류 우선/위험 카운터/외부 배치와 글자 배율 2에서 높이 성장을 확인한다. Select Box는 토글·비활성·눌림 배경 `#F8F8F8`·떼기 전 선택 방지를 확인한다.
- 최종 Debug APK SHA-256: `ce951192e9964dca6124bbb2c3a4d7f09815c6dd6b3dc5527ca2b738bda80e08`. 테스트는 네트워크 연결 없는 구성요소·모의 화면이며 서비스 E2E·Play 설치 버전 검증과 구분한다.
- [빈 입력](2026-11-30-seed-designsystem/captures/report-empty.png), [여러 줄 입력](2026-11-30-seed-designsystem/captures/report-multiline.png), [Checkmark](2026-11-30-seed-designsystem/captures/report-checkmark.png), [탈퇴 Dialog](2026-11-30-seed-designsystem/captures/withdrawal-confirm.png)를 직접 확인했다. [PR #310 캡처](2026-11-30-design-qa.md)와 비교해 Checkmark·Dialog PNG는 바이트까지 동일하다. 입력 캡처는 카운터의 Regular·좌우 2dp 여백, 포커스 2dp 테두리가 반영됐으며 전체 높이는 711→712px이다. 입력란 94dp와 본문·버튼 배치는 유지된다.

## PR 분리

- 토큰·라이트 테마 [PR #312](https://github.com/YAPP-admin/yapp-plus-android/pull/312)는 병합됐습니다. 입력·Field와 선택 공통화 PR은 이를 포함한 최신 develop을 반영하고 공통 변경의 중복을 제거합니다. 초기 공통 커밋 복제 방식에서 발생한 스쿼시 병합 충돌은 develop 반영으로 해소하며 각 PR 전체 변경량이 800줄 이하인지 다시 확인합니다.
- 분리 전 로컬 통합 변경은 +884/−269, 총 1,153줄(PNG 4개 포함)이었습니다. PR별 수치는 각 전체 diff와 GitHub 집계로 다시 검증합니다. 분리 후 브랜치별 빌드·UI 검증 결과는 해당 PR 본문에 기록합니다.
