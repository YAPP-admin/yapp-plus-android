# 송금 상세 컴포넌트 색상 QA

## 대상 환경

- 확인일: 2026-12-11, Asia/Seoul.
- Figma: YAPP+ / UI / `Settle-received`([1752:17309](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-17309)). 로컬 Figma Desktop에서 프레임과 개별 색상·테두리 속성을 확인했습니다.
- 앱: `com.yapp.plus.debug`, 1.0.5(8). develop `894c6b1f`에 색상 수정과 기존 로컬 변경이 포함된 새 Debug APK를 설치했습니다.
- APK SHA-256: `7a0a84c794092cbbd41c0144ec6e67d11bf7bc03b3583fc35b80bbc454ecc0c7`.
- 기기: SM-S931N, Android 17, 세로 1080×2340px, 480dpi, 글자 배율 0.9. 배율·시스템 설정은 변경하지 않았습니다.
- 진입: MY → 뒤풀이 정산 → 보낼 돈 → 미송금 뒤풀이. 실제 API로 조회된 미송금 카드에서 확인했으며 납부 상태는 변경하지 않았습니다.
- 보조 화면: 송금 합계·계좌·중립/정보 안내 Preview를 추가했습니다. 시각 판정은 새 APK의 실기기 화면을 기준으로 합니다.

## 화면별 확인 현황

| ID | 화면·상태 | Figma 기대 | 변경 전 실앱 | 변경 후 실앱 | 판정 |
| --- | --- | --- | --- | --- | --- |
| PAY-01 | 정상 미송금·송금 안내 | `#EFF6FF` 배경, `#0B4596` 글자·아이콘 | 회색 배경·검정 글자·아이콘 | 원본 색상으로 표시, 아이콘 흰 글자 유지 | 일치 |
| PAY-02 | 정상 미송금·계좌 영역 | 무채움, 옅은 1dp 테두리 | 회색 채움·테두리 없음 | 흰 화면이 비치고 옅은 테두리 표시 | 일치 |
| PAY-03 | 정상 미송금·복사 버튼 | 흰 배경·옅은 테두리 | 회색 배경 | 흰 배경·기존 테두리 | 일치 |
| PAY-04 | 정상 미송금·송금 버튼 | `#FF6600` 배경·흰 글자 | 원본 색상 | 유지 | 일치 |
| PAY-05 | 미송금 배지 | `#FA342C` 글자·`#FDF0F0` 배경 | 원본 색상 | 유지 | 일치 |
| PAY-06 | 요청 중·송금 완료·되돌리기 | 이번 수정 대상 외 | 미확인 | 미확인 | 대상 외 |

## 발견 사항과 근거

- PAY-01: [Callout 1792:16131](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1792-16131)은 `bg/informative-weak`, `fg/informative-contrast`를 사용합니다. 공통 색상 토큰과 별도 정보 아이콘을 적용했습니다. 정산자용 중립 안내 기본값은 유지했습니다.
- PAY-02·03: [account 1752:17379](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=1752-17379)은 Fill 없이 Inside 1px `stroke/neutral-weak`를 사용합니다. Figma의 `#000F33`/13.73%는 흰 배경에서 앱의 `#DCDEE3`와 같은 색입니다.
- 변경 후 PNG의 sRGB 원시 픽셀도 확인했습니다: 안내 배경 `(80,570)`은 `#EFF6FF`, 아이콘 `(109,570)`은 `#0B4596`, 계좌 내부 `(500,1140)`는 `#FFFFFF`, 계좌 상단 테두리 `(540,960)`는 `#DCDEE3`입니다. 변경 전 안내·계좌 배경은 `#F3F4F5`였습니다.
- 변경 전·후 실기기 전체 캡처는 계좌 정보가 있어 저장소에 첨부하지 않고 로컬 `/tmp/yapp-pay-amount-before.png`, `/tmp/yapp-pay-amount-after.png`에 보관했습니다. Figma 속성은 로컬 UI에서 직접 확인했습니다.

## 검증과 남은 범위

- `./gradlew ktlintCheck :core:designsystem:assembleDebug :core:designsystem:lintDebug :app:assembleDebug :app:lintDebug` 통과.
- `python3 scripts/check_wiki.py`, `git diff --check` 통과.
- 기기 UI 자동 테스트는 실행하지 않았습니다. 테스트 성공으로 시각 일치를 추정하지 않고 실기기 정상 미송금 화면을 관찰했습니다.
- 최종 기기 상태: 수정된 Debug APK의 같은 송금 상세 화면. 기존 로컬 복사 Snackbar·뒤풀이 변경은 보존했습니다. 이 QA 작업에서 커밋·PR은 생성하지 않았습니다. 검증 중 다른 작업에서 생성된 develop `6a7480b4`에 색상 변경이 포함된 것을 확인했으며 해당 변경은 보존했습니다.
