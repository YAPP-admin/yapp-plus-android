---
authority: canonical
status: active
last_verified: 2026-12-09
---

# 디자인시스템

## SEED 사용 기준과 현재 적용 상태

- 2026-11-30 사용자가 팀에서 당근의 [SEED Design](https://seed-design.io/ai-integration/skill)을 사용한다고 확인했습니다. 공통 디자인 지식은 공식 Foundations와 Components를 참고하며, 앱의 적용 화면은 YAPP Figma와 확정된 후속 디자인 요청을 함께 대조합니다. [DEC-0103](decisions.md#dec-0103--팀의-seed-design-사용-기준)
- 현재 앱은 `:core:designsystem`의 Compose 구현을 사용합니다. 승인된 정비 범위는 공통 Field·Textarea·Checkmark Select Box와 홈 연결, 공통 색상 별칭·간격·모서리 및 라이트 테마 연결입니다. 개별 PR의 적용 상태는 [공통 컴포넌트 현황](design-system-components.md#seed-공통-입력과-선택), 분리 전 통합 검증과 남은 차이는 [SEED 대조 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-seed-designsystem.md)을 따릅니다. [DEC-0104](decisions.md#dec-0104--seed-공통-입력선택과-토큰-정비)
- SEED 공식 문서 인덱스에서 확인한 구현 진입점은 React와 Lynx입니다. Compose 구현·자동 진단을 그 플랫폼의 설치 절차로 대체하지 않습니다. 지원 범위는 작업 시 [공식 인덱스](https://seed-design.io/llms.txt)에서 다시 확인합니다.
- 공식 가이드와 앱 프레임의 값이 다르면 사용 중인 라이브러리 버전·컴포넌트 구성·측정 기준을 확인합니다. [Textarea 본문](https://seed-design.io/components/text-input)의 95px와 달리, [공식 원본 명세](https://github.com/daangn/seed-design/blob/5384a6aac818099539d4d50c6fde053f02ce3b0c/packages/rootage/components/text-input.yaml)는 Large 94px·Medium 82px입니다. 확인한 YAPP Figma의 Large 94와 원본 명세가 일치하며 이 값을 적용합니다. 기존 앱 글꼴은 아래 YAPP Figma의 Pretendard JP 결정이 적용되어 있습니다.

공통 간격은 `YappSpacing`의 SEED dimension 스케일, 모서리는 `YappRadius`의 radius 스케일을 사용합니다. 필요한 컴포넌트가 이 기초 토큰을 참조하고, 화면에만 필요한 고유 치수는 해당 컴포넌트가 소유합니다. 기존 메트릭의 토큰 전환은 실제 값을 보존합니다.

공통 중립·브랜드·위험 색상의 원본을 `YappColor`로 모으고 `YappMainColor`·`YappHomeColor`가 역할을 참조하도록 정리합니다. 라이트 Material 팔레트와 역할 색상의 연결·동적 색상 기본 비활성은 토큰·테마 PR의 구현 범위입니다. 다크 테마는 이번 Figma 검증 범위가 아닙니다.

## 공통 구현의 범위

홈의 별도 `YappHomeTypography`는 같은 값의 `YappTypography.scaleT*`로 통합했습니다. 11/15sp Regular는 `scaleT1Regular`를 사용합니다. 홈 기본 버튼은 `CallToAction`과 같은 52dp·16/22sp 규격을 공유하며 서로 다른 높이·글자 규격은 유지합니다. 작은 시스템 글꼴에서도 홈 버튼의 기존 52dp 최소 높이를 유지하도록 호출부에 `heightIn`을 둡니다. 홈·출석·팀 출석 문자열은 `:core:designsystem`의 리소스로 통합합니다. 홈 계열 상세 헤더와 빈 상태는 `YappHomeDetailHeader`와 `YappHomeEmptyState`를 공유하고, 호출부별 문구와 접근성 설명은 유지합니다. [DEC-0116](decisions.md#dec-0116--디자인시스템-중복-토큰과-홈-전용-문구-정리)

## 색상

공용 Compose 색상 토큰은 `:core:designsystem`의 `theme/Color.kt`에 있는 `YappColor`에서 제공합니다. Figma Components 기준으로 이미 구현한 ARGB 값과 알파값을 보존하면서 컴포넌트와 Preview가 같은 토큰을 사용합니다. 컴포넌트 파일에 고정 색상 리터럴이나 로컬 색상 상수를 새로 두지 않습니다.

[로그인·회원가입 Figma](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487)의 변형은 별도 색상 토큰을 사용합니다. 기존 `primary`와 공용 컴포넌트 기본값을 바꾸지 않습니다.

Feature의 제목·설명·링크·배경에는 공개 `YappMainColor`를 사용합니다. 나머지 공용 색상과 컴포넌트 내부 색상은 `YappColor`에서 관리합니다.

메인 탭의 배경·표면·본문·구분선 색상은 `:core:designsystem/theme/YappMainColor.kt`에서 관리합니다. 공통 헤더·아이콘과 텍스트 행은 `components/main/`의 `YappMainHeader`, `YappIconLabel`로 제공합니다. 화면별 안내 문구와 동작은 Feature가 소유합니다. 인증 화면에서 사용하는 기존 색상 토큰은 변경하지 않습니다.

| 토큰 | 값 | 사용처 |
| --- | --- | --- |
| `brand` | `#FF6600` | CTA·Compact 팝업의 주요 버튼 |
| `splashGradientEnd` | `#FF8500` | 스플래시 화면의 브랜드 세로 그라데이션 끝 색상 |
| `foregroundNeutral` | `#1A1C20` | Auth 입력·Compact 제목·카카오 버튼 글자 |
| `foregroundMuted` | `#555D6D` | Auth 포커스 테두리·커서·Compact 본문 |
| `foregroundSubtle` | `#868B94` | Compact 보조 버튼 글자 |
| `foregroundFaint` | `#B0B3BA` | Auth placeholder |
| `strokeNeutralWeak` | `#DCDEE3` | Auth 기본 테두리 |
| `backgroundBasement` | `#F3F4F5` | Compact 보조 버튼 배경 |
| `kakaoContainer` | `#FAE300` | 카카오 버튼 배경 |

가입의 `다음` 버튼은 활성 상태에 브랜드 색상을 사용합니다. 비활성 상태에는 Figma의 배경 `#F3F4F5`와 글자 `#D1D3D8`을 사용합니다. [Figma 이름 입력](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=321-11558)

## 아이콘

[YAPP Figma 아이콘 모음](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3-57816)의 탭 아이콘 4개와 Lucide 영역의 아이콘 17개를 `:core:designsystem/src/main/res/drawable/`에 제공합니다. 모두 원본 경로·색상·선 두께를 보존한 24dp VectorDrawable이며, Feature는 공통 디자인시스템의 `R.drawable`을 참조합니다.

| Figma 아이콘 | 리소스 |
| --- | --- |
| house, calendar, presentation, user | `ic_navigation_house`, `ic_navigation_calendar`, `ic_navigation_presentation`, `ic_navigation_user` |
| chevron | `ic_chevron_left`, `ic_chevron_right`, `ic_chevron_up`, `ic_chevron_down` |
| brand logo | `ic_apple`, `ic_kakao_chat` |
| bell | `ic_notification`, `ic_notification_badge` |
| menu | `ic_menu` |
| check, notice, info | `ic_status_success`, `ic_status_warning`, `ic_status_info` |
| setting | `ic_settings` |
| question | `ic_help` |
| clock | `ic_clock` |
| map-pin | `ic_map_pin` |
| link | `ic_link` |

단색 탭·방향 아이콘은 화면 상태에 맞는 색상으로 tint할 수 있습니다. 원본의 흰색 기호·빨간 알림 점·회색 배경을 포함한 `ic_status_*`, `ic_notification_badge`, `ic_help`는 Compose `Icon`에 `tint = Color.Unspecified`를 지정하거나 `Image`로 표시해 리소스 색상을 보존합니다. 브랜드 로고도 원본 색상을 보존해 사용합니다.

## YAPP 로고

홈의 `graphic_yapp_logo`는 [Figma YAPP-logo](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=142-23072) 자체를 SVG로 내보내 변환한 `res/drawable/graphic_yapp_logo.xml`입니다. 원본의 80×30 영역, 내부 여백, 네 개의 경로, `#1A1C20` 색상과 투명 배경을 보존합니다. 홈은 기존 `R.drawable.graphic_yapp_logo`와 80dp×30dp 크기로 표시합니다.

스플래시 화면의 흰색 Y 심볼은 [Figma splash](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-14582)의 벡터 경로를 `:app`의 `drawable/ic_yapp_splash_symbol.xml`로 변환해 사용합니다. 리소스의 50dp×70dp 영역과 원본 경로의 내부 여백을 유지합니다.

Android 앱 표시 이름은 `Yapp`입니다. 런처 아이콘은 [Figma의 512×512 앱 아이콘](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1167-25275)을 기준으로 합니다. 주황색 그라데이션과 흰색 Y 심볼을 벡터로 제공하며 Android 8 이상은 런처 모양에 맞춰 아이콘을 표시합니다. 상태 표시줄과 알림창의 작은 푸시 아이콘은 동일한 Y 경로를 24dp 투명 배경에 흰색으로 표시합니다.

## 그래픽과 UI 에셋

[Figma Graphic 페이지](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3-26431)의 Hero 8종, Point 6종, None 1종은 Figma 벡터 레이어를 Android VectorDrawable `res/drawable/graphic_*.xml`로 변환해 제공합니다. 드롭다운 방향 표시 2종과 인증 화면 뒤로가기 아이콘도 [Figma Components](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3-17002) 및 [Icons](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3-57816)의 벡터 레이어를 사용합니다. Compose에서는 `painterResource(R.drawable.*)`로 표시하고 컴포넌트가 기존 표시 크기를 지정합니다.

Figma의 알파 마스크는 VectorDrawable의 클리핑 경로로 옮겼습니다. 원본의 `mix-blend-mode:multiply`는 VectorDrawable에 대응 속성이 없어 생략했으며, 겹친 음영 일부는 달라질 수 있습니다. Figma SVG에 잘못된 `NaN` 좌표가 있던 경로는 그 점을 제외하고 앞뒤의 유효 좌표를 연결했습니다. `ic_input_required.xml`은 같은 모양의 Figma 레이어를 찾지 못해 기존 16dp PNG의 중앙 4dp 점을 벡터로 다시 그린 에셋이며, 기존 크기와 색을 유지합니다.

## 하단 내비게이션

`:core:designsystem/components/navigation/`의 `YappBottomNavigation`은 탭 배치·상단 구분선을, `YappBottomNavigationItem`은 아이콘·라벨·선택 상태와 탭 semantics를 담당합니다. App이 아이콘 리소스, 표시 라벨, 선택 상태와 클릭 콜백을 전달하고 탭 선택 상태와 화면 연결도 App에서 소유합니다. 공통 컴포넌트는 앱 Navigation에 의존하지 않습니다. 컴포넌트 Preview는 `:core:preview`의 재사용 enum parameter provider를 사용합니다.

탭 바의 좌우 여백은 10dp입니다. 탭은 기준 폭 70dp를 사용하며, 다섯 탭을 배치할 공간이 부족하면 폭이 균등하게 줄어듭니다. 탭 바 아래는 Figma의 하단 여백 34dp와 Android 내비게이션 인셋 중 큰 값을 확보합니다. 상위 레이아웃이 확보한 시스템 인셋도 이 여백에 포함합니다. [Figma 하단 내비게이션](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=222-40353)

## 타이포그래피

YAPP 앱의 Compose 타이포그래피 기준은 [YAPP Figma Typography 페이지](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=3-50739)입니다. 구현은 `:core:designsystem`의 `YappTypography` 토큰과 `YappTheme`의 Material 3 타이포그래피 매핑을 사용합니다.

모든 스타일은 Pretendard JP와 Figma에서 지정한 `"ss10" 1` 글꼴 기능을 사용합니다. 크기·행간·자간은 Compose `sp` 단위이며, 자간은 Figma 글자 크기에 백분율을 적용한 절대값입니다.

| Figma 토큰 | 글꼴 굵기 | 크기 | 행간 | 자간 |
| --- | ---: | ---: | ---: | ---: |
| Display 1 / Bold | 700 | 56 | 72 | -1.7864 |
| Display 2 / Bold | 700 | 40 | 52 | -1.128 |
| Title 1 / Bold | 700 | 36 | 48 | -0.972 |
| Title 2 / Bold | 700 | 28 | 38 | -0.6608 |
| Title 3 / Bold | 700 | 24 | 32 | -0.552 |
| Heading 1 / Bold | 600 | 22 | 30 | -0.4268 |
| Heading 2 / Bold | 600 | 20 | 28 | -0.24 |
| Headline 1 / Regular | 400 | 18 | 26 | -0.0036 |
| Headline 1 / Bold | 600 | 18 | 26 | -0.0036 |
| Headline 2 / Bold | 600 | 17 | 24 | 0 |
| Body 1 / Normal Regular | 400 | 16 | 24 | 0.0912 |
| Body 1 / Normal Medium | 500 | 16 | 24 | 0.0912 |
| Body 1 / Normal Bold | 600 | 16 | 24 | 0.0912 |
| Body 1 / Reading Regular | 400 | 16 | 26 | 0.0912 |
| Body 2 / Normal Regular | 400 | 15 | 22 | 0.144 |
| Body 2 / Normal Medium | 500 | 15 | 22 | 0.144 |
| Body 2 / Normal Bold | 600 | 15 | 22 | 0.144 |
| Body 2 / Reading Regular | 400 | 15 | 24 | 0.144 |
| Label 1 / Normal Medium | 500 | 14 | 20 | 0.203 |
| Label 1 / Normal Bold | 600 | 14 | 20 | 0.203 |
| Label 2 / Regular | 400 | 13 | 18 | 0.2522 |
| Label 2 / Medium | 500 | 13 | 18 | 0.2522 |
| Label 2 / Bold | 600 | 13 | 18 | 0.2522 |
| Caption 1 / Bold | 600 | 12 | 16 | 0.3024 |
| Caption 2 / Bold | 600 | 11 | 14 | 0.3421 |

Figma의 Bold 표기는 해당 스타일의 실제 글꼴 굵기를 따릅니다. 본문·레이블의 Bold와 헤딩·캡션의 Bold는 Pretendard JP SemiBold(600)입니다.

앱에서 Figma 스타일을 직접 쓸 때는 `YappTypography`의 대응 속성을 사용합니다. `MaterialTheme.typography` 소비자를 위해 Material 3 15개 슬롯은 이 토큰들에 연결됩니다. 새 색상·컴포넌트 토큰은 해당 Figma 기준이 확인될 때 별도 결정으로 추가합니다.

글꼴은 공식 [Pretendard 저장소 v1.3.9](https://github.com/orioncactus/pretendard/tree/v1.3.9)에서 가져오며, 재배포를 위해 `:core:designsystem/src/main/assets/fonts/OFL-1.1.txt`를 함께 둡니다.

## 수정된 홈 디자인 토큰

[Figma 홈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=222-40284)은 `YappHomeColor`와 공통 `YappTypography.scaleT*`로 표현합니다. 배경 `#F3F4F5`, 검정 액션 `#2A3038`, 오류 `#FA342C`와 원본의 11–26sp·15–35sp 스타일을 사용합니다. 공통 기본값과 다른 탭의 표현은 유지합니다.

홈의 비활성 출석 버튼은 배경 `#F3F4F5`와 글자 `#D1D3D8`을 사용합니다. 세션 시작 안내의 날짜와 시간은 `7일 14:00에 세션이 시작돼요` 형식으로 표시합니다. [Figma 메인 - None](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=418-16229)

정규 세션의 출석 완료 카드는 58dp 달력 행과 40dp `HomeSecondarySmall` 버튼을 사용합니다. 달력에는 실제 세션 날짜를 흰 글자로 표시한 주황색 출석 배지와 `출석` 라벨을 둡니다. 팀 세션의 승인 상태도 같은 달력 배지 리소스를 사용합니다. [Figma 출석 완료 카드](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=810-11334)

팀 세션의 홈 카드도 40dp 버튼을 사용하며 인증 사진을 올릴 수 있을 때 버튼 아래에 도움말을 표시합니다. 사진 안내의 앨범 버튼과 결석 안내의 문의 버튼은 52dp·12dp 모서리의 옅은 회색 버튼을 사용합니다. 팀원 목록의 본인 표시는 20dp 회색 배지와 11sp Bold 글자를 사용합니다. [Figma 팀 카드](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=810-11509) · [사진 안내](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1091-11966) · [팀원 선택](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=965-21177)

홈 빠른 메뉴의 두 그래픽과 출석 완료의 캐릭터·좌우 장식, tooltip 화살표·코드 오류 아이콘은 해당 Figma 레이어를 PNG로 직접 내보낸 `:feature:home`의 `drawable-nodpi/home_*.png`입니다. 빠른 메뉴는 원본 카드에서 실제 보이는 101.5×70dp 영역을 유지합니다. 기존 YAPP 로고와 빈 상태 벡터도 재사용하며, 작은 빈 상태는 원본의 50% 투명도를 적용합니다. 완료 그래픽의 원형 배경은 Figma Frame의 채움·반경으로 구성하고, 세 레이어는 Motion context의 공통 2초 타임라인을 Compose에서 재생합니다. 시스템 애니메이션이 꺼져 있으면 정적인 완료 그래픽을 표시합니다.

선택된 출결 보고 유형은 `#1A1C20` 테두리와 흰색 가운데를 둘러싼 같은 색의 링을 표시합니다. 홈의 `ic_home_report_radio_*`는 기본·선택 상태의 Figma 원본을 변환한 24dp VectorDrawable입니다. [Figma 출결 보고](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=652-5401)

## 개발 화면의 원본 정합성

`develop`의 화면 표현은 [Figma 앱 화면 페이지](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487)의 실제 프레임을 기준으로 합니다. 기존 Typography 페이지와 다른 화면별 `scale/t*` 스타일은 `YappTypography.scaleT*` 토큰으로 제공합니다. 모두 자간 0이며 Regular 400, Medium 500, Bold 700을 사용합니다.

| 토큰 크기 | 글자 / 행간(sp) |
| --- | --- |
| t1 | 11 / 15 |
| t2 | 12 / 16 |
| t3 | 13 / 18 |
| t4 | 14 / 19 |
| t5 | 16 / 22 |
| t6 | 18 / 24 |
| t7 | 20 / 27 |
| t8 | 22 / 30 |
| t10 | 26 / 35 |

글꼴 패딩은 사용하지 않고 행간은 가운데 정렬하며 첫 줄·마지막 줄도 자르지 않습니다(`includeFontPadding = false`, `LineHeightStyle.Trim.None`). 이 설정으로 22sp 행간과 상하 15dp 여백을 사용하는 가입 CTA가 원본의 52dp 높이를 유지합니다.

- 인증 제목은 26/35sp, Google 버튼은 54dp, 가입·출석 CTA는 52dp입니다.
- 메인 헤더는 54dp, 하단 탭은 시스템 내비게이션 영역을 제외한 64dp입니다. 상세·설정 헤더는 왼쪽 뒤로가기와 가운데 제목을 배치하며 공지 상세에는 하단 탭을 표시하지 않습니다.
- 공지 유형 탭은 한 줄 너비를 확보하고, 목록은 상단부터 배지·제목·날짜를 표시합니다. 날짜는 한국 시간의 `yyyy.MM.dd (E)`로 표시합니다.
- 일정은 날짜 열 70dp, 열 간격 16dp, 행의 위아래 여백 20dp를 사용합니다. 정규 세션 배지는 노란색이며 별도의 진행 상태 배지나 오늘 배경을 추가하지 않습니다.
- 커뮤니티 뒤풀이 목록은 44dp 상단 탭, 36dp 필터 칩, 20dp 마감 배지와 14dp Figma 달력 아이콘을 사용합니다. 진행 중 배지는 배경 `#FFF2EC`와 글자 `#E14D00`을 사용합니다. 일정 표기는 서울 시각의 `MM.dd (E) HH:mm` 형식입니다. [Figma 뒤풀이 목록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1437-6052), [마감 목록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1755-17663)
- 정산 폼은 52dp 입력 필드와 하단 버튼, 80dp 증빙 사진 타일, 은행 선택 시트를 사용합니다. 첫 증빙 사진은 대표 사진으로 표시합니다. [Figma 정산하기](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-16848), [은행 선택](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1839-27229)
- 뒤풀이 종료 화면에 정산 목록과 하단 정산 추가 버튼을 배치합니다. 정산 현황은 금액 카드, 수금 진행 막대, 미송금·송금 완료 필터와 자동 알림 안내를 사용합니다. 송금 화면은 미송금 합계와 정산자별 계좌·증빙·송금 상태를 표시하며, MY 정산 목록은 밑줄 탭과 상태 필터를 사용합니다. [Figma 정산 등록](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-16692), [정산 현황](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1805-19959), [송금하기](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-17309), [보낼 돈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1755-18107), [받을 돈](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1805-19865)
- 송금 상세의 계좌 이체 안내는 `bg/informative-weak`(`#EFF6FF`) 배경과 `fg/informative-contrast`(`#0B4596`) 글자·아이콘을 사용합니다. 계좌 영역은 채움 없이 `stroke/neutral-weak`(흰 배경에서 `#DCDEE3`) 1dp 테두리, 복사 버튼은 흰 배경·같은 테두리를 사용합니다. 중립색 정산 안내의 기본 표현은 유지합니다. [Figma 안내](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1792-16131) · [Figma 계좌](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-17379)
- 로그아웃 팝업은 너비 272dp·모서리 16dp, 인증 안내 팝업은 너비 285dp입니다. 홈 입력 시트는 가로 여백 10dp와 모서리 16dp를 적용하고 Android 시스템 내비게이션 영역 위에 배치합니다.

인증 그래픽은 벡터 변환에서 생긴 클리핑·음영 차이를 없애기 위해 해당 Figma 그래픽 레이어 자체를 내보낸 PNG를 `drawable-nodpi`에 제공합니다. 화면 전체 이미지를 UI로 사용하지 않습니다.

| 리소스 | Figma 그래픽 레이어 |
| --- | --- |
| `graphic_login.png` | `222:40179` |
| `graphic_auth_complete.png` | `222:40089` |
| `graphic_auth_problem.png` | `222:40103` |
| `graphic_auth_pending.png` | `222:40239` |

화면 크기·시스템 바·키보드 영역은 Android의 실제 inset을 따릅니다. Figma의 iOS 상태 바와 홈 인디케이터는 앱 UI로 그리지 않습니다. 메뉴와 프로필 표현은 [공용 정책](https://github.com/YAPP-admin/yapp-plus-policy)의 관련 정책 ID와 Figma를 확인합니다.
