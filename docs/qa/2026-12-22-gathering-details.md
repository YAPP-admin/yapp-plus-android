# 소모임 상세 UI 검증

- 근거: [참여자 Figma 1792:40707](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40707), [주차·활동 1792:40733](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40733), [글 상세 1792:40846](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x?node-id=1792-40846), COM-03·MEM-05와 #268의 개발 API 연결 승인.
- 참여자·직군·기수, 주차 인증 현황·활동 목록, 글·사진·댓글 목록·반응·본인 글 삭제 확인을 상태와 콜백으로 표시합니다. 요청·권한 판단·이동은 포함하지 않습니다. 신규 등록은 승인된 범위대로 비활성 안내를 유지합니다.
- 확인되지 않은 참여자 모집 상태는 추정하지 않습니다. 글이 없거나 조회 중이면 댓글 수를 0으로 만들지 않고 해당 영역을 표시하지 않습니다.
- 컴포넌트별 debug Preview 7개와 Gathering 모듈·App의 Debug 빌드/lint, 전체 ktlintCheck로 컴파일·연결을 검증합니다. 현재 PR 단독 설치·실서버 검증은 후속 App 연결에서 진행합니다. Notion 원문 두 페이지의 연결 계정 접근 불가 상태는 유지합니다.
- 아래 이미지는 초기 통합 worktree `feature/268-gathering-api`(기준 develop `bf356cd3`)의 동일 표시 코드를 테스트 상태로 설치한 비교 자료입니다. API 36 전용 에뮬레이터 `medium_phone`, 1080×2400px, density 420. 현재 PR의 실서버 응답이나 단독 설치 확인으로 간주하지 않습니다.

<img src="images/gathering-participants-baseline.png" width="300" />
<img src="images/gathering-delete-baseline.png" width="300" />
