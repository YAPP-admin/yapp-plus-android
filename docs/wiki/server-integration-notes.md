---
authority: canonical
status: active
last_verified: 2026-12-18
---

# 서버 연결 확인 기록

제품 정책을 정의하는 문서가 아니라 확인 당시 서버 계약과 Android 구현의 차이를 보존하는 기록입니다. 최신 제품 기준은 [공용 정책](https://github.com/YAPP-admin/yapp-plus-policy)의 정책 ID로 확인합니다. 계약·배포·구현 상태는 작업마다 재확인합니다.

## 회원 승인 계약 확인 (2026-12-16)

아래는 정책 출처 통합 전의 미커밋 조사 기록입니다. 당시의 일부 조회 허용 안내는 현재 [MEM-03](https://github.com/YAPP-admin/yapp-plus-policy/blob/main/members.md)의 승인 전 접근 정책과 다릅니다. 후속 구현은 MEM-03을 기준으로 진행하고 서버와의 차이를 확인해야 합니다.

> 2026-12-16 확인한 [서버 dev 계약](https://github.com/YAPP-admin/yapp-plus-backend/blob/78dc90974e835c485a13bb1dd389b267a41d4843/APIDOC.md#앱-공통-승인-권한과-로그인-응답)은 로그인·가입 성공 응답의 `user.reviewStatus`에 `APPROVED`, `PENDING`, `REJECTED`를 포함합니다. Member가 없는 기존 계정은 `null`이며 승인으로 간주하지 않습니다. 서버는 업무 요청마다 승인을 재확인하고 `403 MEMBER_APPROVAL_REQUIRED`, 조회 장애 시 `503 MEMBER_APPROVAL_CHECK_UNAVAILABLE`을 반환합니다. 프로필·이번 주 세션·일정·공지 조회와 탈퇴 등 예외는 서버의 [접근 정책](https://github.com/YAPP-admin/yapp-plus-backend/blob/78dc90974e835c485a13bb1dd389b267a41d4843/api/src/main/kotlin/backend/yappplus/auth/UserApiAccessPolicy.kt)을 따릅니다.
>
> Android는 현재 응답의 이름만 사용하며 승인 상태 파싱·저장·복원과 접근 분기는 미반영입니다. 공통 가입 완료 화면을 사용하고, 로그인·가입 성공 또는 저장된 세션 확인 뒤 메인으로 이동합니다. 대기 회원의 일부 조회를 허용하는 위 정책에 맞춰 연결해야 합니다. 재신청·제적 상태의 API 계약은 별도 확인이 필요합니다. 이번 확인은 서버 소스·문서 기준이며 운영 API의 배포 상태와 실응답은 미검증입니다.

## 소모임 Repository와 DI 연결 (2026-12-22)

- [#268](https://github.com/YAPP-admin/yapp-plus-android/issues/268)의 후속 Data 범위입니다. 공용 정책 COM-03·MEM-05와 승인된 개발 API 범위의 의미는 바꾸지 않습니다.
- Backend `dev@4251cdb`의 DTO를 순수 Domain 모델로 변환하고 식별자·주차·사진·커서·필수 nullable 필드를 확인합니다. HTTP 401/403·404·409를 조회·변경 상황에 맞는 Domain 실패로 전달하며 코루틴 취소는 전파합니다.
- GatheringDataModule이 인증 HttpClient → DataSource → Repository를 Hilt에 조립합니다. App·Feature의 실제 호출 진입점은 아직 연결하지 않습니다. 신규 인증 등록·편집 API는 추가하지 않습니다.
- API·매핑 경계의 단위 테스트 11건과 Data 전체 테스트를 통과했습니다. 실제 개발 계정의 서버 데이터 변경 E2E는 미검증입니다.
