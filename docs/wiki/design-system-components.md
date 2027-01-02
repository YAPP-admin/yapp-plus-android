---
authority: canonical
status: active
last_verified: 2026-11-27
---

# 디자인시스템 공통 컴포넌트

공통 Compose 컴포넌트는 `:core:designsystem`의 `components/` 패키지에 둡니다. 자세한 배치 규칙은 [모듈 구조](module-structure.md)를 따릅니다.

## YappText

공통 Compose 텍스트는 `:core:designsystem`의 `components/text/YappText.kt`에서 제공합니다. `YappText`는 Material 3 `Text`를 감싸며 `TextStyle`을 그대로 받습니다. 디자인 토큰이나 화면별 스타일을 `style`로 전달할 수 있습니다.

호출부에서 `style`과 `color`를 명시합니다. 정렬, 장식, 최소·최대 줄 수, 줄바꿈, overflow, 레이아웃 콜백을 지원합니다. 시스템 글꼴 크기 설정을 적용하기 위해 `LocalDensity`를 변경하지 않습니다.

```kotlin
YappText(
    text = "출석 정보를 확인해 주세요.",
    style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.padding(horizontal = 16.dp),
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
)
```

컴포넌트 사용 범위는 공통으로 관리할 텍스트 표현입니다. 기능 화면의 상태·동작 로직은 각 Feature 모듈에 둡니다.

## 메인 헤더

메인 탭에서 재사용하는 제목·선택 아이콘 표현은 `components/main/YappMainHeader.kt`에서 제공합니다. 제목, 선택 아이콘, leading 슬롯과 클릭 콜백을 받아 표시하며 App이나 Feature의 내비게이션 상태를 소유하지 않습니다. 개별 Preview는 `src/debug`에 둡니다.

## 불러오기 오류 상태

`components/state/YappLoadError.kt`의 `YappLoadError`는 일정·게시판 상세처럼 다시 불러오기 동작이 필요한 화면의 공통 오류 표현입니다. 350×170dp 오류 일러스트, `scaleT7Bold` 제목, `scaleT5Regular` 안내, 중립색 40dp 다시 시도 버튼을 표시합니다. 가로 여백 20dp와 본문 아래 52dp 여백을 유지합니다. 오류 문구와 버튼 텍스트는 디자인시스템 리소스를 공유합니다. 요청과 재시도 동작은 호출 Feature가 소유하고 `onRetry`로 연결합니다.

## 메인 아이콘 라벨

`components/main/YappIconLabel.kt`의 `YappIconLabel`은 공통 아이콘과 한 줄 텍스트를 가로로 표시합니다. 아이콘 리소스와 텍스트를 받고 선택적으로 tint를 적용합니다. 아이콘 크기·간격·텍스트 스타일은 디자인시스템 토큰으로 고정하며, 화면별 문구와 아이콘 선택은 호출부가 소유합니다. 홈 세션과 일정 항목에서 함께 사용합니다.

## 당겨서 새로고침

`components/refresh/YappPullToRefreshBox.kt`의 `YappPullToRefreshBox`는 Material 3의 당김 제스처를 공통으로 제공하며 브랜드 색상 표시기와 흰색 표면을 사용합니다. 새로고침 상태와 요청 콜백은 호출부가 소유하고, 제스처 상태는 공통 컴포넌트가 관리합니다. `showIndicator`는 페이지네이션 로딩처럼 표시기를 숨길 때 사용합니다. 개별 Preview는 `src/debug`의 `components/refresh/YappPullToRefreshBoxPreview.kt`에 둡니다.

## Chip·Dropdown 표현 인자

`YappChip`의 `color`·`size`·`style`과 `YappDropdown`의 `placeholder`·`size`는 호출부에서 명시합니다. 기존 Preview는 이전 기본값을 직접 전달해 같은 표현을 유지합니다. `Modifier`와 Dropdown의 `enabled` 기본값은 유지합니다.

## 확인 팝업

`YappAlertDialogVariant.CompactConfirmation`과 `CompactCriticalConfirmation`은 최대 너비 272dp, 모서리 20dp, 버튼 높이 40dp를 공유합니다. [활동 인증 삭제 확인창](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3010-19119)은 `CompactCriticalConfirmation`을 사용해 오른쪽 삭제 버튼에 `critical` 색을 적용합니다.

## 로그인·회원가입용 변형

[Figma 로그인·회원가입](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487)에서 확인한 변형만 명시적으로 선택합니다. 기존 기본값과 호출부 표현은 유지합니다.

- `YappButtonVariant.SolidBrand`와 `YappButtonSize.CallToAction`은 `#FF6600`, 18sp/24sp, 12dp 모서리, 가운데 정렬 CTA입니다. 비활성 상태는 버튼 전체를 50% 투명도로 표시하며 입력을 받지 않습니다.
- `YappButtonVariant.Kakao`와 `YappButtonSize.Social`은 높이 최소 54dp, 16sp/24sp, 12dp 모서리입니다. Feature가 제공자 로고를 36dp `leadingIcon` 슬롯에 전달하며 컴포넌트는 실제 인증을 수행하지 않습니다. 현재 로그인 화면은 Figma의 Google 버튼에 맞춰 `OutlinedAssistive`와 `Social` 변형을 사용하고, 18dp Google 로고를 슬롯 가운데 표시합니다.
- `YappTextFieldVariant.Auth`는 기존 `size` 대신 54dp 높이와 12dp 모서리를 사용합니다. `title`을 생략하면 라벨과 라벨 간격이 없습니다. 실제 포커스를 반영하되 호출부의 오류·성공 상태를 덮어쓰지 않습니다. 입력값과 검증은 호출부가 소유하며 `keyboardOptions`·`keyboardActions`로 IME를 연결합니다.
- `YappAlertDialogVariant.Compact`는 기본 최대 너비 285dp(호출부의 `compactWidth`로 조정), 16dp 모서리, 왼쪽 정렬 제목·본문, 44dp 높이와 8dp 모서리 버튼, 45% 배경 dim을 사용합니다. 닫기·제보 같은 행동은 호출부 콜백에 전달합니다.
- `YappAlertDialog`는 텍스트와 동작 사이에 선택적 Compose content를 받을 수 있습니다. 진행 중처럼 문구 대신 로딩 인디케이터를 보여 주는 상태에 사용하며 기본 텍스트 레이아웃은 유지합니다.
- `AuthErrorDialog`의 `YappAlertDialogVariant.AuthError`는 최대 너비 285dp와 왼쪽 정렬 문구, 높이 40dp의 가로 버튼 두 개, 45.5% 배경 dim을 사용합니다. 보조 버튼은 회색 배경과 `foregroundNeutral` 글자, 기본 버튼은 브랜드 배경과 흰 글자를 사용합니다. [Figma 로그인 오류 팝업](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=375-11316)

표현 상태는 `src/debug`의 `AuthComponentsPreview.kt`에서 확인합니다. 화면·상태 전이와 제공자 로고 리소스는 각 Feature가 소유합니다.

## 인증 공통 표현

`components/auth/`의 `AuthLayout`, `AuthHeading`, `AuthGraphic`, `AuthPrimaryAction`, `AuthErrorDialog`는 표시값과 콜백으로 인증 UI 표현을 재사용합니다. `AuthLayout`은 뒤로 버튼과 content·bottom 슬롯을 제공하고 시스템 뒤로 가기·inset은 App에서 공급합니다. 오류 문구와 닫기·제보 행동도 호출부에서 전달합니다.

각 컴포넌트는 `src/debug`의 `components/auth/AuthPreviews.kt`에 개별 Preview를 갖습니다. 화면·목적지·검증 규칙·인증 연동은 이 공통 표현의 책임에 포함하지 않습니다.

## 홈 Figma 변형

- 홈 빠른 메뉴의 전체 세션·출결 보고 카드는 높이 70dp와 12dp 모서리를 사용합니다. 출결 보고의 내보낸 일러스트는 카드에 보이는 102×70dp 영역을 이미 포함하므로 확대하거나 추가 이동하지 않고 오른쪽 위에 배치합니다. 제출 콜백 연결은 Feature에서 담당합니다.

- `YappButtonSize.CallToAction`는 52dp·16sp/22sp·12dp 모서리, `HomeSecondary`는 44dp·14sp/19sp·8dp 모서리입니다. 홈 출석 버튼의 `HomeAttendance` 변형은 활성 상태에 검정 배경과 흰 글자를, 비활성 상태에 `#F3F4F5` 배경과 `#D1D3D8` 글자를 사용합니다.
- `YappButtonSize.CompactAction`은 최소 높이 36dp·14sp/19sp Bold·8dp 모서리입니다. 번개 오픈카톡 입장은 `OutlinedAssistive`와 조합합니다. [Figma 참여 중 상세](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22707)
- `YappBottomSheetVariant.Home`은 가로 바깥 여백 10dp, 기본 모서리 16dp, 52×4dp 핸들을 포함한 32dp 상단 영역, 본문 가로/하단 여백 18dp와 46% dim을 제공합니다. 필요하면 호출부가 `shape`를 전달할 수 있으며 제출 보고 시트는 Figma에 맞춰 24dp 모서리를 사용합니다. `isDismissible=false`이면 제출 중 숨김 전이를 막습니다. 기존 기본 변형은 유지합니다.
- `YappToastVariant.Home`은 가로 전체 너비, 46dp 최소 높이, 8dp 모서리와 확인 액션을 제공합니다. 메시지·닫기 상태는 Feature에서 전달합니다.
- `YappToastVariant.Snackbar`는 가로 전체 너비, 8dp 모서리, 내부 좌우 18dp·상하 14dp 여백, 흰색 본문과 주황색 확인 액션을 제공합니다. 홈은 출결 보고 완료 시 탭 바 위에 좌우 16dp·하단 14dp 여백을 두고 표시합니다. [Figma 출결 보고 완료](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=526-13920)
- 번개 생성 성공 Snackbar는 커뮤니티 콘텐츠의 하단 여백 16dp를 사용해 만들기 FAB와 겹쳐 표시합니다. Scaffold의 하단 탭 영역은 침범하지 않으며 다른 Toast 호스트의 기본 여백은 변경하지 않습니다. [#455](https://github.com/YAPP-admin/yapp-plus-android/issues/455)
- `YappToastHost`는 기존 기본 표현을 유지하며 필요 시 `variant = YappToastVariant.Snackbar`와 `actionText`를 받아 확인 액션으로 메시지를 닫습니다. 읽기 시간은 접근성 권장 타임아웃을 반영합니다.
- `YappTextFieldVariant.Home`은 기존 50dp 높이·12dp 모서리의 한 줄 입력 변형이며 현재 보고 사유 입력에는 사용하지 않습니다. 보고의 `HomeReportReasonField`는 공통 `YappTextArea`를 호출하고 30자 필수 검증은 Feature·Domain이 소유합니다. [QA 반영 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-design-qa.md)
- `YappMainHeader.iconTint`는 홈의 알림 색상을 선택하며 기본 호출부 표현은 유지합니다.
- 새로운 변형의 개별 Preview는 `src/debug`의 `components/HomeControlsPreviews.kt`에 둡니다.

## My Figma 변형

- `YappChipSize.Profile`은 13sp/18sp 글자, 가로 10dp·세로 2dp 여백과 8dp 모서리를 사용합니다. `YappChipColor.Brand`와 함께 프로필의 활동회원 배지를 표시합니다. 개별 Preview는 `src/debug`의 `components/chip/ProfileChipPreview.kt`에서 확인합니다.
- `YappMainColor.basement`, `layerFill`, `critical`, `criticalWeak`는 My 요약 카드 배경과 결석 배지에 사용하는 Figma 색상입니다.
- My·설정의 API 연결 범위와 표시 정책은 [DEC-0043](decisions.md#dec-0043--my-출석-조회-연결과-figma-ui-기준)을 따릅니다.

## 리플을 사용하지 않는 컨트롤

- 클릭·선택·토글에는 `noRippleClickable`, `noRippleSelectable`, `noRippleToggleable`을 사용해 클릭과 접근성 동작을 유지할 수 있습니다.
- `YappClickableSurface`와 `YappButton`은 리플을 표시하지 않습니다. Material3 컨트롤에는 필요한 범위에 `WithoutRipple`을 적용합니다.

## SEED 공통 입력과 선택

기초 토큰은 `YappSpacing`·`YappRadius`, 눌림 색은 `YappMainColor.transparentPressed`, 설명의 Regular 스타일은 `YappTypography.scaleT3Regular`로 제공합니다. 기초 토큰·테마는 PR #312에 반영했습니다. 입력과 선택 PR은 이를 포함한 develop을 기준으로 각각 검증합니다. 적용 상태는 아래 범위별로 구분합니다. 근거·통합 캡처와 미검증 범위는 [SEED 대조 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-seed-designsystem.md)을 따릅니다.

### 입력·Field

- 입력·Field 적용 상태: 공통 `YappField`·`YappFieldFooter`·`YappTextArea`와 Home 사유 입력을 연결했습니다. Footer는 오류 우선·외부 카운터·t4 Regular·좌우 2dp·간격 8dp입니다. Textarea는 Large 94·Medium 82, 최소 세 줄·자동 성장, 포커스/오류 2dp와 disabled/readonly 배경을 제공합니다. `maxLength`는 표시 기준이며 업무 검증은 Feature·Domain이 소유합니다. 기존 required 배지 옵션은 유지합니다. 개별 Preview는 `SeedInputPreviews.kt`입니다.

### 선택

- 선택 적용 상태: 공통 `YappSelectBox`와 Home 선택 UI를 연결했습니다. Checkmark·레이블·선택적 설명, 선택/미선택/비활성/눌림과 전체 터치 대상을 제공합니다. 기본 Checkbox와 Home 단일 유형의 RadioButton semantics를 구분하고 눌림은 검정 7/255 알파를 흰 표면에 합성하며 리플은 없습니다. Radiomark·None·다중 열·축소 모션은 미지원입니다. 개별 Preview는 `SelectBoxPreview.kt`입니다.

### 토큰·테마

- 토큰·테마 적용 상태: 공통 중립·브랜드·위험 색을 `YappColor` 역할 별칭으로 통합했습니다. Button/Input 메트릭의 실제 값을 보존해 간격·모서리 토큰을 참조하며 라이트 Material 팔레트를 연결하고 dynamicColor 기본값을 false로 바꿨습니다. 다크 팔레트·기존 Auth 색·Pretendard JP는 유지합니다.

## 콘텐츠 탭과 필터 선택

`components/tab/YappContentTab.kt`와 `components/chip/YappFilterChip.kt`는 커뮤니티에서 사용하던 탭·필터의 표현을 공유합니다. 선택 상태·문구·입력 콜백만 받으며 화면 이동과 조회를 소유하지 않습니다. 기존 CommunityTab·CommunityFilterChip은 이 컴포넌트에 위임해 표시와 콜백을 유지합니다. 소모임은 Designsystem을 직접 소비하므로 다른 Feature에 의존하지 않습니다. 두 컴포넌트의 Preview는 `src/debug`에 있습니다.
