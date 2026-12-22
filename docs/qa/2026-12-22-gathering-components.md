# 소모임 공통 표시 컴포넌트 검증

- 근거: [활동 목록 Figma 1792:40733](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40733), [글 상세 1792:40846](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40846), #268의 승인된 개발 API 연결 범위.
- 목록·필터·작성자·인증 카드·반응 수는 Domain 모델을 표시하고 입력 콜백만 전달합니다. 로딩·실패 피드백은 확인된 Domain 실패를 표시합니다. 요청·내비게이션과 운영 공개는 포함하지 않습니다.
- 공용 정책 COM-03·MEM-05를 따르며 제품 정책 의미 변경은 없습니다. Notion 원문 두 페이지는 이전 조사에서 연결 계정의 접근이 불가했음을 유지합니다.
- 이 PR에서는 컴포넌트별 debug Preview 6개와 Gathering 모듈·App의 Debug 빌드/lint, 전체 ktlintCheck로 연결을 검증합니다. 현재 PR 단독 설치 앱 확인은 후속 App 연결 단계에서 진행합니다.
- 아래 이미지는 이전 통합 worktree `feature/268-gathering-api`(기준 develop `bf356cd3`)에서 동일한 표시 코드를 사용해 테스트 상태를 주입한 설치 앱을 촬영한 비교 자료입니다. API 36 전용 에뮬레이터 `medium_phone`, 1080×2400px, density 420. 이 PR의 서버 실응답이나 단독 설치 검증으로 간주하지 않습니다.

<img src="images/gathering-activity-baseline.png" width="300" />
