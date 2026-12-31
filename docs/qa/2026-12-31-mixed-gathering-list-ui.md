# 소모임·번개 혼합 목록 UI 검증

- 작업: [Android #434](https://github.com/YAPP-admin/yapp-plus-android/issues/434), `develop@1c1a4a3b` 기반 UI/UX 변경.
- 근거: [Figma 전체 목록 2768:16080](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2768-16080), [번개 필터 2694:21870](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-21870), COM-03·COM-04·MEM-05, DEC-0138.
- 범위: `GatheringMixedListScreen`과 카드·유형/모집 배지·필터·만들기 버튼·요청 피드백. 입력 상태를 사용하는 Feature UI 검증이며 App의 커뮤니티 탐색과 실제 계정 흐름은 후속이다.
- UI 입력은 서버 순서를 보존한다. 필터 변경·열기·만들기·새로고침·다음 페이지는 외부 콜백에 전달한다. 같은 ID의 서로 다른 유형도 별도 키와 클릭 대상을 갖는다. 실패 재시도와 새로고침 콜백을 구분해 호출자가 같은 커서의 요청을 재시도할 수 있다.

## 원본 대조 기준

- 목록 좌우 16dp, 카드 간격 14dp, 72dp 썸네일·12dp 모서리, 카드 상하 16dp, 4dp 텍스트 간격, 기존 Designsystem 타이포그래피를 사용한다.
- 전체에서는 소모임/번개 유형 배지, 번개 필터에서는 서버의 모집 중/마감 배지를 사용한다. 인원으로 모집 상태를 계산하지 않는다.
- 번개 시간 미정은 원본의 문구를 사용한다. 소모임은 YAP-296의 기존 카드 계약에 따라 모집 마감 시각을 표시하고 정원이 없으면 현재 인원만 표시한다.
- 썸네일은 입력 URL을 사용하는 동적 슬롯이다. 가짜 상태의 null 사진에는 기존 이미지 기본 배경을 사용한다. 원본의 체크무늬는 사진 검수 이미지이며 운영 정적 자산으로 추가하지 않는다.
- 만들기 아이콘은 Figma가 반환한 16×16 SVG를 `gathering_add.svg`에 보관하고 16dp 슬롯에 표시한다.
- 목록 부분을 대조한다. App이 소유하는 헤더·상위 탭·하단 탐색과 iOS 시스템 UI는 이번 컴포넌트의 입력 범위 밖이다.

## 실행 결과

- Android API 36 에뮬레이터에서 라이브러리 계측 테스트의 가짜 상태 화면을 검수했다. 기기 설정은 720×1600px·280dpi, 컴포넌트 영역은 393×593dp이고 캡처는 688×1038px이다.
- `GatheringMixedListUiTest` 5개가 통과했다. 유형별 클릭·순서, 필터/만들기 콜백, 초과 인원·서버 모집 상태·시간 미정, 오류 재시도, 초기/추가 로딩·빈 상태, 1.5배 글꼴의 긴 제목·nullable 정원을 확인했다.
- 화면 자료: [전체](assets/mixed-gathering-list-ui/all.png) · [번개/초과 인원](assets/mixed-gathering-list-ui/flash.png) · [큰 글꼴/정원 없음](assets/mixed-gathering-list-ui/large-font.png). 목록 배치·문구·배지·만들기 아이콘을 원본의 같은 상태에 대조했다.
- `./gradlew ktlintCheck :domain:build assembleDebug lintDebug :feature:community:gathering:testDebugUnitTest :feature:community:gathering:assembleDebugAndroidTest`가 성공했다. Domain 28개·소모임 Feature 24개 단위 테스트가 통과했다.
- 마지막 UI 수정 후 전체 ktlintCheck와 소모임·Designsystem·App의 Debug 빌드/lint, 계측 APK 빌드와 UI 테스트 5개를 다시 통과했다. Wiki·diff 검사도 통과했다.
- 최초 전체 빌드의 홈 알림 KSP 오류는 해당 작업을 소스 변경 없이 재실행해 통과했고 이후 전체 빌드가 성공했다.
- 실제 계정의 API 응답·사진 만료·화면 이동은 미검증이다. 커뮤니티의 기존 서비스 연결과 Release 준비 중 화면은 이 UI를 소비하지 않는다.

## 후속

- 새 Repository와 ViewModel 연결, 유형별 상세·생성 이동, 사진 URL 만료 후 재발급 및 실제 계정 흐름.
- COM-04와 서버의 오늘 번개 목록 노출 조건 재확인. 표시 UI에서는 날짜로 걸러내거나 재정렬하지 않는다.
- 전체 번개 기능의 정책 반영 상태는 유지한다.
