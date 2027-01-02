---
authority: canonical
status: active
last_verified: 2026-12-25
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
- 검증과 미검증 범위는 [검증 기록](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-12-22-gathering-api.md)에 기록합니다.

## 소모임 활동 조회 계약 호환 (2026-12-28)

- 기준은 Backend `dev@83aafbdf0df041c1a3b1e29bbf384f044958577b`와 [서버 PR #339](https://github.com/YAPP-admin/yapp-plus-backend/pull/339)입니다.
- 주차 조회와 글 매핑은 양의 주차를 허용합니다. 활동 기간과 쓰기 권한은 서버 응답을 따릅니다.
- 활동 카드는 저장 참조와 구분되는 `photoPreviewUrls`를 사용합니다. 서명 URL은 만료되므로 목록 새로고침 또는 화면 재진입 시 갱신합니다.
- COM-03의 기간 정책 변경은 [정책 PR #10](https://github.com/YAPP-admin/yapp-plus-policy/pull/10)의 병합 상태를 따로 확인합니다.
- 매핑 검증은 `GatheringRepositoryTest`의 서버 계약 응답을 사용합니다.

## 소모임·번개 혼합 목록 계약 준비 (2026-12-31)

- 기준은 Android `develop@e04348bd`, Backend `dev@c1ce698a3f0208bed7123ad74b09354bc8a83897`의 [목록 API](https://github.com/YAPP-admin/yapp-plus-backend/blob/c1ce698a3f0208bed7123ad74b09354bc8a83897/APIDOC.md#앱-모임-목록), 공용 정책 `c84b7c8`의 COM-03·COM-04·MEM-05입니다. Android 작업은 [#431](https://github.com/YAPP-admin/yapp-plus-android/issues/431)에 연결합니다.
- `GatheringListRepository`와 Data 구현을 추가했습니다. 기존 `GatheringDataSource`의 `GET /api/gatherings`를 재사용하며 `ALL`의 서로 다른 카드 응답을 유형별로 매핑합니다. 같은 ID의 소모임과 번개는 유형을 포함한 별도 키를 갖습니다.
- 소모임의 정원은 nullable이고 번개는 참여 인원이 정원을 넘어도 서버 모집 상태를 보존합니다. 번개의 날짜와 선택 시간은 분리해 매핑합니다. 이미지 URL은 HTTPS만 사용하고 null·해석할 수 없는 값은 기본 이미지 입력으로 둡니다.
- 기존 소모임 상세는 이전 `GatheringPage` 계약을 유지합니다. Debug 커뮤니티 모임 탭은 혼합 목록 Repository를 소비하고 `type + id`로 상세 이동을 연결합니다. Release 준비 중 화면은 유지합니다.
- COM-04는 KST 기준 내일 이후 번개를 목록에 노출하지만 확인한 서버 구현과 문서는 시작 전인 오늘 번개도 반환합니다. 사용자와 확인한 서버 기준으로 클라이언트에서 날짜 조건을 추가하거나 재정렬하지 않습니다. 공용 정책과 서버 차이는 서버 쪽에 남아 있습니다.
- `GatheringListRepositoryTest`는 혼합·단독 응답, 유형별 식별, 필터·cursor, null 정원·선택 시간·사진, 초과 참여, 잘못된 응답·HTTP 실패·취소를 검증합니다. 운영 API 실응답과 설치 앱의 혼합 목록은 미검증입니다.

## 번개 상세·생성 Domain·Data 연결 (2027-01-01)

- 기준은 Android `develop@f4489050`, Backend `dev@c1ce698a3f0208bed7123ad74b09354bc8a83897`의 [API 문서](https://github.com/YAPP-admin/yapp-plus-backend/blob/c1ce698a3f0208bed7123ad74b09354bc8a83897/APIDOC.md#번개-필터와-대표-사진-재발급), COM-04·MEM-05입니다. Domain은 [#436](https://github.com/YAPP-admin/yapp-plus-android/issues/436), Data는 [#438](https://github.com/YAPP-admin/yapp-plus-android/issues/438)에 연결합니다.
- 상세·참여자·대표 사진 조회와 사진 예약/업로드 완료 후 생성을 `ImpromptuRepository`로 정의했습니다. 상세는 `ImpromptuCard`, 참여자는 확인된 본인·방장·직군·팀 이름을 사용하며 상세 응답에 없는 권한 플래그를 추가하지 않습니다.
- 생성 초안의 모집 마감은 KST `LocalDateTime`, 시작 시간은 nullable `LocalTime`입니다. 업로드 완료 사진은 `reference`·`reservationExpiresAt`, 조회 이미지는 `url`·`expiresAt`을 가집니다. 서명 URL과 헤더는 Data의 업로드 호출 안에서 처리합니다.
- 원격 DataSource는 상세·참여자·이미지 DTO, 사진 예약 → 익명 PUT → 예약 반환과 `201` 생성 ID를 처리합니다. Repository는 ID·MIME/크기·예약 만료·분 단위 입력과 상세 응답의 ID 일치를 검증하며, 업로드 뒤 만료된 예약도 생성에 사용하지 않습니다. Hilt는 인증 API client와 인증 없는 사진 전용 client를 구분해 조립합니다.
- HTTP 인증·권한·없음·입력 오류와 PUT 실패를 구분합니다. 생성 전송 뒤 네트워크·파싱·성공 ID 확인에 실패하면 `CreationUnconfirmed`로 반환하고 자동 재전송하지 않습니다. 확정 HTTP 오류는 본문을 해석하지 못해도 상태에 따라 처리합니다.
- Fake·MockEngine으로 위 검증과 KST 입력 보존·실패 분류·재전송 없음·취소 전파를 확인합니다. 기존 사진 체크섬·바이트 보존·인증 분리 테스트를 유지합니다. 운영 API·실제 S3 업로드와 설치 앱 흐름은 미검증입니다. 상세·생성 UI와 목록 Feature 연결, 기존 목록의 오늘 번개 노출과 COM-04의 차이 확인은 후속입니다.

## 번개 참여·취소와 생성 입력의 Domain·Data 연결

- [#445](https://github.com/YAPP-admin/yapp-plus-android/issues/445)의 첫 단계로 `ImpromptuParticipationRepository`·실패 유형과 `ImpromptuCreationRules`를 준비합니다. 서버 근거는 위 `dev@c1ce698a3f0208bed7123ad74b09354bc8a83897`의 번개 참여·취소·생성 API이며 COM-04·MEM-05를 참조합니다.
- 참여·취소는 각 `YappResult<Unit, ImpromptuParticipationFailure>`를 반환합니다. Data는 인증된 `POST /api/impromptus/{id}/participants`와 `DELETE /api/impromptus/{id}/participants/me`를 호출하고 204만 성공으로 처리합니다. HTTP 상태와 충돌·방장 취소 금지 코드를 매핑하며 자동 재전송하지 않고 취소를 전파합니다. 화면 상태·목록 갱신은 후속 Feature 범위입니다.
- 생성 입력은 원문 길이·필수 값·정원과 KST 미래 마감·선택 시작 시간·분 단위를 검증합니다. Data의 생성 Repository가 공유 규칙으로 입력을 확인하며 사진·정원 상한도 Domain 상수를 사용합니다. 업로드 자체와 예약 만료는 기존 Data가 처리합니다. Domain 경계 테스트와 Data의 미전송 검증·MockEngine HTTP 테스트로 연결을 확인합니다.

## 번개 생성 제출 Feature 연결 (2027-01-02)

- [#445](https://github.com/YAPP-admin/yapp-plus-android/issues/445)의 생성 입력·선택기 연결 후, 검증된 대표 사진 바이트를 Repository에 전달하고 업로드 완료 예약으로 번개 생성을 요청합니다.
- 업로드 중 폼 편집·중복 제출·화면 이탈을 차단합니다. 확정된 실패 뒤 사용자가 다시 제출할 때만 유효한 사진 예약을 재사용하며 사진 교체·무효 응답·만료 후에는 새 예약을 요청합니다. 업로드 뒤 모집 마감과 예약 만료를 재검증합니다.
- POST 시작을 SavedStateHandle에 표시하며 생성 성공 ID와 미확정 상태를 복원합니다. 생성 호출의 미확정 오류 및 별도 확정 실패로 분류되지 않은 Unavailable에서는 폼을 잠그고 목록 확인 안내를 제공하며 자동·수동 재전송을 막습니다. 서버 idempotency 키 없이 화면을 새로 열거나 앱 데이터가 지워진 이후까지 중복 방지를 보장하지는 않습니다.
- 성공 시 Feature는 부모에 완료 콜백을 전달합니다. Debug App은 생성 화면을 닫고 기존 모임 탭에 반환되며 목록이 새로 조회됩니다. 성공 알림을 한 번 표시합니다. 운영 계정 API/S3 실검증은 후속입니다.

## 번개 생성 입력 오류 표시 (2027-01-02)

- COM-04와 기존 생성 검증을 유지합니다. 입력이 비어 있거나 마감 날짜·시간 중 한 항목이 미완료면 비활성화 상태만 유지하고, 유효하지 않은 이름·내용·정원과 완료된 마감의 과거/번개 일시 충돌은 해당 필드 아래 오류 문구로 표시합니다.
- 화면 활성 기간에 KST 마감 경계에서 검증을 다시 수행해 버튼 상태와 오류를 갱신합니다. 기존 업로드 직후·서버 제출 전 검증은 유지합니다.
- 문자 수 제한은 기존 Android 동작을 유지했습니다. 서버는 Unicode 코드 포인트 수를, Android는 UTF-16 길이를 확인하는 차이가 있어 별도의 정합성 검토 대상입니다.

## 번개 수정 계약 (2027-01-02)

- [#457](https://github.com/YAPP-admin/yapp-plus-android/issues/457), COM-04·MEM-05·NOTI-02 및 Backend `dev@c1ce698a`의 [수정 API](https://github.com/YAPP-admin/yapp-plus-backend/blob/c1ce698a3f0208bed7123ad74b09354bc8a83897/APIDOC.md#L2511-L2521)를 기준으로 합니다.
- 모집 중에는 모든 입력, 마감 후 시작 전에는 이름·내용·대표 사진·오픈카톡 링크만 변경하며 예정 모집 마감과 정원 및 일시는 기존대로 유지합니다. 시작 이후 수정 불가입니다. 유효 참가자 일정 변경 알림 발행은 서버 계약입니다.
- YAP-319 Backend #368의 dev 소스 계약은 수정 PUT의 `thumbnailReference` 생략/null 시 기존 사진을 유지합니다. Android는 수정 전용 draft의 photo가 null이면 키를 생략하고, 교체 시에만 검증된 새 예약을 전송합니다. 생성 요청은 기존처럼 photo 필수입니다. 서명 URL의 저장 키 추출·기존 사진 재업로드는 수행하지 않습니다. Backend 배포 및 실제 쓰기 API 검증은 별도이며 Android 작업 범위에 포함하지 않습니다.

## 팀별 인증 모아보기 홈 배너 (2026-12-25)

- 공용 회원 정책(MEM-01)과 iOS `HomeTeamAttendanceBanner`를 기준으로 현재 활동 기수 PLAYER·STAFF에게 한국 시간 기준 이번 주 TEAM 세션이 있을 때 표시합니다. 세션 시작 여부, 출석 가능 여부 및 승인 사진 수는 배너 노출 조건이 아닙니다.
- 홈이 이미 조회한 `GET /api/sessions/current-week`의 주간 범위와 선택 세션을 재사용합니다. 현재 기수 여부는 `GET /api/users/me`, `GET /api/generations/current/sessions`의 기수 ID를 대조합니다. 누락·조회 실패 시 배너를 숨깁니다.
- `GET /api/sessions/current-week/team-attendance-photos`는 인증 목록에 진입해서 조회합니다. 2026-12-25 확인 당시 운영 OpenAPI에는 이번 주 인증 현황·기수별 인증 사진·세션별 피드 조회 API가 없어 별도 서버 반영이 필요합니다.


## 2026-12-25 배포 대상 Android 정합성

- 비교 기준: Android `develop@c9cff4b4`, Frontend `main@5187bce`, Backend `dev@7a59240`, 공용 정책 `96f7493`. 소모임·번개는 이번 작업 범위에서 제외했습니다.
- 회원 승인(MEM-03·MEM-04, Android PR #411·#416–#419): 로그인·가입 응답의 `UserResponse.reviewStatus`가 `APPROVED`인 경우만 메인 진입을 허용합니다. `PENDING`·`REJECTED`는 별도 안내, `null`·미지원 상태는 확인 실패로 처리합니다. 실제 세션 갱신 응답에는 사용자 정보가 없고 `GET /api/users/me`에도 심사 상태가 없으므로 복원·푸시 진입 전에는 승인 회원만 접근 가능한 `GET /api/users/me/notifications` 응답 상태로 승인 여부를 확인하며 본문은 사용하지 않습니다. 거절·조회 실패 시 승인으로 추정하지 않으며 대기·반려를 구별할 수 없는 경우 재로그인으로 확인합니다. 진행 중 `403 MEMBER_APPROVAL_REQUIRED`도 회원 화면 접근을 차단합니다. 대기 화면의 자동 재조회를 하지 않으며 수동 재로그인, 문의, 로그아웃·탈퇴를 제공합니다. 확인 당시 운영 서버에서 재신청·반려 사유 제공 API가 확인되지 않아 후속으로 남습니다.
- 팀 인증(HOME-03, Android PR #410·#415): [iOS 모아보기 변경 #938](https://github.com/YAPP-admin/yapp-plus-frontend/pull/938) 및 [빈 상태 #959](https://github.com/YAPP-admin/yapp-plus-frontend/pull/959)를 참조했습니다. 사진 URL은 메모리 캐시만 허용하고 디스크 캐시를 금지하며 만료·오류 회복을 제한합니다. 2026-12-25 16:40 KST 운영 OpenAPI 재확인에서도 위 배너 절의 모아보기 조회 API 3개는 모두 미노출(0/3)로, 서버 배포 확인이 선행되어야 합니다.
- 정산(COM-02, Android PR #412): 원 단위 청구액과 소수점 미리보기를 구분하고 [Figma Settle-confirm](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=2742-15795)의 확인 화면에서 승인한 뒤 신규 등록을 요청합니다. 취소는 저장·업로드를 실행하지 않습니다.
- 검증: 개발·운영 OpenAPI를 조회하고 서버 소스와 대조했습니다. Android Debug·Release 빌드, 단위 테스트, 가짜 서버 응답 기반 `SessionOperationNavigationUiTest` 9개로 승인 거절·푸시 차단·진행 중 승인 거절·로그아웃·탈퇴 등을 검증했습니다. 실서비스 계정 가입·탈퇴 및 서버·운영 DB 쓰기는 수행하지 않았습니다. 이 기록은 앱 배포 완료를 뜻하지 않습니다.
