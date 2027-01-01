# 번개 상세 컴포넌트 디자인 QA

- 기준: 2027-01-01 KST, #442의 `9bd1c750` 이후 QA 수정. COM-04·MEM-05·DEC-0139. Figma Desktop의 YAPP+ / ㄴ UI / Inspect에서 프레임·컴포넌트 속성을 확인하고 MCP 원본 내보내기를 보존했습니다.
- 환경: API 36 `emulator-5582`, 1080×2400px·420dpi·시스템 글꼴 1.0. 계측 테스트는 393dp 너비의 컴포넌트 조합이며 실제 앱 상세 화면과 별도로 판정합니다. `29기`·`9/2명`은 주입한 테스트 값입니다.
- 최종 테스트 APK SHA-256: `b1628667ba21b959de985e4ca7876bf49c774a001d9635bb2f269d5483d3178b`. 화면 폭·데이터·시스템 바 차이를 구분하고 글꼴 1.5배는 추가 접근성 조건으로만 확인했습니다.

| 범위 | Figma 원본 | 수정 후 판정 | 근거 |
| --- | --- | --- | --- |
| 정보·헤더 | [기본](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22353), [방장](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=3011-18556) | 일치 | 해당 컴포넌트의 여백·타이포·공용 아바타·24dp 관리 SVG를 대조. 전체 화면의 단락 간격·하단 버튼은 대상 외. |
| 참여자 행·배지 | [participant-row](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22376) | 일치 | 기본 행 40dp·행 사이 12dp, 방장 배지 배경/글자와 구분선 토큰을 수정하고 캡처로 확인. |
| 입장 버튼·오픈카톡 | [참여 중](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22707) | 일치 | Desktop의 버튼 내용 폭 25 + 가로 패딩 28 + 테두리 2 = 55dp, 높이 36dp. 박스는 내용 319×43 + 패딩·테두리 = 353×73dp. |
| 기수·직군 | [최종 수정 요청](https://www.figma.com/file/LUFGoDnVmwJT43QhecBI8x#2061561655) | 일치(표시 입력) | 원본에 남은 팀 표시는 후속 요청에 따라 기수로 교체. 알려진 기수와 미확인 표시를 테스트. |
| 실제 기수 조회·전체 상세/생성·이동 | [API 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/dev/APIDOC.md) | 미검증·대상 외 | 명단 계약에는 기수 필드가 없습니다. Domain·Data 보완 후 Feature가 실제 값을 전달해야 합니다. |

- DQ-01: 행의 상하 6dp를 제거해 52→40dp로 맞추고 12dp 간격은 부모가 배치합니다. 방장 배지는 기존 `brandWeakSurface`(#FFF2EC)·`brandContrast`(#E14D00), 구분선은 흰 바탕의 `border` 토큰으로 수정했습니다.
- DQ-02: `generationNumber`를 필수 nullable UI 입력으로 분리했습니다. 팀 이름에서 기수를 추정하지 않고 미확인은 `—`로 표시합니다. 현재 프레임의 팀 문구와 후속 댓글의 기수 요청은 구분합니다.
- DQ-03: 입장 버튼 최소 폭을 기존 56→55dp로 보정했습니다. 모집 중·마감, 시간 미정·수동 마감, 미확인 값·방장 우선 배지, 긴 제목·큰 글꼴과 콜백을 확인했습니다.

검증 통과: 전체 `./gradlew ktlintCheck`, Impromptu AndroidTest APK 빌드·lint, Designsystem/App 빌드·lint, UI 계측 테스트 2건, Wiki·diff 검사. 최종 APK의 같은 테스트를 직접 실행해 캡처를 추출했습니다. 명령과 상세 결과는 [PR #442](https://github.com/YAPP-admin/yapp-plus-android/pull/442)에 기록합니다.

<img src="assets/2027-01-01-impromptu-components/figma-default.png" width="200" /> <img src="assets/2027-01-01-impromptu-components/figma-joined.png" width="200" /> <img src="assets/2027-01-01-impromptu-components/figma-host.png" width="200" />
<img src="assets/2027-01-01-impromptu-components/info-members.png" width="300" /> <img src="assets/2027-01-01-impromptu-components/large-font.png" width="300" />

복원·재개: 검증용 APK를 에뮬레이터에서 제거했습니다. Figma 디자인 원본은 변경하지 않았습니다. 기수 API 계약 보완과 전체 화면·실제 요청·이동은 후속이며 공용 정책의 번개 미반영 표시는 유지합니다.
