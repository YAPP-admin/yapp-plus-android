---
authority: canonical
status: active
last_verified: 2026-12-22
---

# 서버 연결 확인 기록

제품 정책을 정의하는 문서가 아니라 확인 당시 서버 계약과 Android 구현의 차이를 보존하는 기록입니다. 최신 제품 기준은 [공용 정책](https://github.com/YAPP-admin/yapp-plus-policy)의 정책 ID로 확인합니다. 계약·배포·구현 상태는 작업마다 재확인합니다.

## 회원 승인 계약 확인 (2026-12-16)

아래는 정책 출처 통합 전의 미커밋 조사 기록입니다. 당시의 일부 조회 허용 안내는 현재 [MEM-03](https://github.com/YAPP-admin/yapp-plus-policy/blob/main/members.md)의 승인 전 접근 정책과 다릅니다. 후속 구현은 MEM-03을 기준으로 진행하고 서버와의 차이를 확인해야 합니다.

> 2026-12-16 확인한 [서버 dev 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/78dc90974e835c485a13bb1dd389b267a41d4843/APIDOC.md#앱-공통-승인-권한과-로그인-응답)은 로그인·가입 성공 응답의 `user.reviewStatus`에 `APPROVED`, `PENDING`, `REJECTED`를 포함합니다. Member가 없는 기존 계정은 `null`이며 승인으로 간주하지 않습니다. 서버는 업무 요청마다 승인을 재확인하고 `403 MEMBER_APPROVAL_REQUIRED`, 조회 장애 시 `503 MEMBER_APPROVAL_CHECK_UNAVAILABLE`을 반환합니다. 프로필·이번 주 세션·일정·공지 조회와 탈퇴 등 예외는 서버의 [접근 정책](https://github.com/YAPP-admin/yapp-plus-backend/blob/78dc90974e835c485a13bb1dd389b267a41d4843/api/src/main/kotlin/backend/yappplus/auth/UserApiAccessPolicy.kt)을 따릅니다.
>
> Android는 현재 응답의 이름만 사용하며 승인 상태 파싱·저장·복원과 접근 분기는 미반영입니다. 공통 가입 완료 화면을 사용하고, 로그인·가입 성공 또는 저장된 세션 확인 뒤 메인으로 이동합니다. 대기 회원의 일부 조회를 허용하는 위 정책에 맞춰 연결해야 합니다. 재신청·제적 상태의 API 계약은 별도 확인이 필요합니다. 이번 확인은 서버 소스·문서 기준이며 운영 API의 배포 상태와 실응답은 미검증입니다.

## 소모임 개발 API 연결 (2026-12-22)

- 기준: Backend `dev@4251cdb257b29f572e783507efdbbc6acba4e298`, Frontend `main@8c06d64213529e2940b5fdc3f9f943646000b665`, 공용 정책 `96f7493a983cb276987106d34b5ffc80da568be6`의 COM-03·MEM-05. 사용자 승인 범위는 [#268](https://github.com/YAPP-admin/yapp-plus-android/issues/268)에 기록했습니다.
- 구현: `:domain`·`:data`에 사용자 조회와 좋아요·삭제 계약을 두고 `:feature:community:gathering`에서 소비합니다. App이 기존 커뮤니티의 콘텐츠 슬롯과 상세 내비게이션을 연결합니다. 개발 빌드에만 노출하며 Release의 기존 준비 중 화면을 유지합니다.
- API: `GET /api/gatherings`, `GET /api/gatherings/{id}/participants`, `GET /api/gatherings/{id}/activity`, `GET /api/gatherings/{id}/posts/{postId}`, `GET …/comments`, `PUT/DELETE …/likes/me`, `DELETE …/posts/{postId}`.
- 미확인 이미지 참조는 URL로 조립하지 않습니다. 상세의 HTTPS 사진 URL은 영구·메모리 캐시에 저장하지 않고 로드 실패 시 상세를 한 번 다시 조회하며 이후 수동 재시도를 제공합니다. 목록 미리보기 URL은 YAP-252, 대표 이미지 URL은 YAP-242, 참여자 상세 모집 상태는 YAP-250이 후속입니다.
- 조회 권한과 종료 시각은 서버가 최종 검증합니다. 개발 API의 비멤버 열람 허용과 공용 정책 MEM-05의 참여·열람 대상 문구 차이는 이번 개발 범위 승인으로 다루며, 정책 변경 PR #5를 병합된 정책으로 취급하거나 운영 공개로 확대하지 않습니다.
- 신규 인증 등록·신규 사진 업로드·편집 저장·댓글 작성/수정/삭제·번개는 포함하지 않습니다. 수정용 업로드는 기존 `postId`가 필요하므로 신규 글에 재사용하지 않습니다.
- 검증과 미검증 범위는 [검증 기록](../qa/2026-12-22-gathering-api.md)에 기록합니다.

## 팀별 인증 모아보기 홈 배너 (2026-12-25)

- 공용 회원 정책(MEM-01)과 iOS `HomeTeamAttendanceBanner`를 기준으로 현재 활동 기수 PLAYER·STAFF에게 한국 시간 기준 이번 주 TEAM 세션이 있을 때 표시합니다. 세션 시작 여부, 출석 가능 여부 및 승인 사진 수는 배너 노출 조건이 아닙니다.
- 홈이 이미 조회한 `GET /api/sessions/current-week`의 주간 범위와 선택 세션을 재사용합니다. 현재 기수 여부는 `GET /api/users/me`, `GET /api/generations/current/sessions`의 기수 ID를 대조합니다. 누락·조회 실패 시 배너를 숨깁니다.
- `GET /api/sessions/current-week/team-attendance-photos`는 인증 목록에 진입해서 조회합니다. 2026-12-25 확인 당시 운영 OpenAPI에는 이번 주 인증 현황·기수별 인증 사진·세션별 피드 조회 API가 없어 별도 서버 반영이 필요합니다.
