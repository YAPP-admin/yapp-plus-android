# 번개 상세 표시 컴포넌트 검증

- 기준: Android `develop@99c8b97a` + #441 변경. COM-04·MEM-05, DEC-0139. iOS 회원 웹 `main@9cbd39d3`은 번개 상세가 준비 중이므로 표시 원본으로 사용하지 않습니다.
- Figma: [기본](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22353), [참여 중](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=2694-22707), [방장](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=3011-18556)의 정보·명단·헤더·오픈카톡 영역만 대조합니다.
- API 36 `emulator-5582` / E2E_Playground, 1080×2400px, 420dpi. 393dp 너비에서 debug fixture로 컴포넌트를 조합한 계측 테스트이며 앱의 연결된 상세 화면이 아닙니다. iOS 시스템 표시·참여 버튼·명단 제목과 전체 화면 간격은 후속 화면 조립 범위입니다.
- 정적 아바타와 뒤로 아이콘은 기존 공용 리소스를 사용합니다. 관리 SVG는 Figma 원본을 로컬 raw에 보관하고 원본과 같은 24×24dp에 표시합니다. 대표 사진 슬롯은 후속입니다.

기본 배율에서 정보 간격·타이포·아바타·관리 아이콘과 오픈카톡을 대조했습니다. 입장 버튼의 실제 56×36dp, 관리 아이콘의 24×24dp 렌더링과 뒤로·관리·입장 콜백을 계측 테스트로 확인했습니다. 큰 글꼴 1.5배는 원본에 없는 접근성 조건으로, 긴 제목의 줄바꿈·팀명의 말줄임과 직군·라벨 가독성을 확인했습니다.

통과: 전체 모듈 빌드·lint, 전체 ktlintCheck, Domain 28·Data 168·기존 Gathering 24개 단위 테스트, 새 UI 테스트 2개, Wiki·diff 검사. 최종 표시 보완 뒤 Impromptu·Designsystem·App 빌드/lint와 전체 ktlintCheck를 다시 통과했고 같은 최종 APK의 계측 테스트 2개를 직접 실행해 아래 캡처를 추출했습니다. 검증용 APK는 추출 후 에뮬레이터에서 제거했습니다.

```bash
./gradlew ktlintCheck :domain:build assembleDebug lintDebug :data:testDebugUnitTest :feature:community:gathering:testDebugUnitTest
./gradlew ktlintCheck :feature:community:impromptu:assembleDebugAndroidTest :feature:community:impromptu:lintDebug :core:designsystem:assembleDebug :core:designsystem:lintDebug :app:assembleDebug :app:lintDebug
adb -s emulator-5582 install -r -t feature/community/impromptu/build/outputs/apk/androidTest/debug/impromptu-debug-androidTest.apk
adb -s emulator-5582 shell am instrument -w -r -e class com.yapp.plus.feature.community.impromptu.ImpromptuComponentsUiTest com.yapp.plus.feature.community.impromptu.test/androidx.test.runner.AndroidJUnitRunner
```

<img src="assets/2027-01-01-impromptu-components/info-members.png" width="300" /> <img src="assets/2027-01-01-impromptu-components/large-font.png" width="300" />

미검증: 실제 로그인/API, 전체 상세·생성 화면과 내비게이션. 상세 화면·대표 사진 슬롯·생성 폼은 선행 UI 병합 뒤 순서대로 준비하고 실제 요청·권한·이동은 Feature에서 연결합니다. 공용 정책의 번개 미반영 표시는 유지합니다.
