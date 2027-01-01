# 번개 상세 화면 디자인 QA · 2027-01-01

Figma Desktop의 YAPP+ / ㄴ UI / Inspect에서 아래 프레임을 직접 탐색했습니다. 기준은 COM-04·MEM-05·DEC-0139이며 정책 의미는 변경하지 않았습니다. 비교 자료는 이 PR 소스의 debug fixture를 설치한 계측 테스트 렌더링으로, 실제 API·로그인·내비게이션 검증과 구분합니다.

환경은 API 36 E2E_Playground(`emulator-5582`), 세로 1080×2400px·420dpi·시스템 글꼴 1.0입니다. 캡처 영역은 393×756dp(1032×1985px)로 창 안에 들어갑니다. iOS 상태 바 62·홈 인디케이터 34는 제외했습니다. 참여 중 원본은 높이 942이므로 같은 너비에서 스크롤로 마지막 행을 확인했습니다. 추가 접근성 조건은 CompositionLocal 글꼴 1.5배이며 시스템 설정은 바꾸지 않았습니다.

| 화면·상태 | Figma 원본 | 테스트 렌더링·판정 |
| --- | --- | --- |
| 기본 | [2694:22353](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22353), [PNG](assets/2027-01-01-impromptu-components/figma-default.png) | [기본](assets/2027-01-01-impromptu-detail-screen/detail-default.png): 일치. 헤더 54·버튼 353×52·하단 패딩 12·구분 8·멤버 간격 12를 확인했습니다. 세로 누적 위치는 420dpi 반올림 오차 2dp 안에서 검사합니다. |
| 참여 중 | [2694:22707](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22707), [PNG](assets/2027-01-01-impromptu-components/figma-joined.png) | [참여 중](assets/2027-01-01-impromptu-detail-screen/detail-joined.png): 일치. 오픈카톡·본인 배지·취소 버튼과 본문 스크롤 중 버튼 고정을 확인했습니다. 성공 스낵바는 후속 Feature 이벤트 범위입니다. |
| 방장 | [3011:18556](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=3011-18556), [PNG](assets/2027-01-01-impromptu-components/figma-host.png) | [방장](assets/2027-01-01-impromptu-detail-screen/detail-host.png): 일치. 시간 미정·관리 버튼·하단 버튼 없음과 공용 아바타·관리 SVG 렌더링을 확인했습니다. |
| 사진 슬롯 | [3014:20440](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=3014-20440), [PNG](assets/2027-01-01-impromptu-detail-screen/figma-cover.png) | 슬롯 배치 일치. [실패](assets/2027-01-01-impromptu-detail-screen/detail-cover-error.png)는 방장 fixture에 사진 실패를 주입했습니다. 높이 180·너비 393 유지, 오류 콜백과 갱신 URL의 로컬 이미지 로딩을 검사했습니다. 원본 체크무늬는 앱 자산으로 사용하지 않았으며 실제 서버 사진은 미검증입니다. |
| 조회 상태·큰 글꼴 | 전용 프레임 없음 | Figma 시각 판정 대상 외. [멤버 실패](assets/2027-01-01-impromptu-detail-screen/detail-members-error.png)는 기존 모임의 로딩·오류·재시도 표현을 재사용합니다. [큰 글꼴 상단](assets/2027-01-01-impromptu-detail-screen/detail-large-font-top.png)·[하단](assets/2027-01-01-impromptu-detail-screen/detail-large-font-bottom.png)에서 긴 내용과 마지막 멤버·고정 버튼의 접근성을 확인했습니다. |

원본의 팀 표시는 [최종 기수+직군 요청](https://www.figma.com/file/LUFGoDnVmwJT43QhecBI8x#2061561655)을 적용했습니다. `29기`는 명시적인 테스트 입력입니다. API의 기수 필드·선택 기준 보완 → Domain/Data → Feature 전달이 남아 있으며 팀이나 로그인 회원 정보로 다른 참여자의 기수를 만들지 않습니다. 미확인은 기존 컴포넌트의 `—`를 유지합니다.

검증 APK SHA-256은 `f3126ab87f23e4985c7f2af18a91a0b1106f7e21f1c41fead0355086c3e353f7`입니다. `./gradlew :feature:community:impromptu:assembleDebugAndroidTest` 후 해당 APK를 설치하고 `adb -s emulator-5582 shell am instrument -w -r -e class com.yapp.plus.feature.community.impromptu.ImpromptuDetailScreenUiTest,com.yapp.plus.feature.community.impromptu.ImpromptuComponentsUiTest com.yapp.plus.feature.community.impromptu.test/androidx.test.runner.AndroidJUnitRunner`로 실행해 `OK (7 tests)`를 확인했습니다. 새 화면 5건은 위치·콜백·비활성 입력·독립 재시도·사진 실패/교체·큰 글꼴 스크롤을 검증하고 기존 컴포넌트 2건도 통과했습니다. 실행 성공과 위의 실제 캡처 시각 판정을 구분했습니다.

통과한 전체 검증은 `./gradlew ktlintCheck :domain:build assembleDebug lintDebug`, `python3 scripts/check_wiki.py`, `git diff --check`입니다. 캡처 추출 뒤 검증 APK를 제거했고 Figma 디자인은 변경하지 않았습니다. 실제 요청·권한·이동과 참여/취소 처리, 생성 폼 UI는 후속 범위입니다.
