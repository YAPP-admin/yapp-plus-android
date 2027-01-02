---
authority: canonical
status: active
last_verified: 2026-11-30
---

# YAPP LLM Wiki

YAPP 출석 Android 앱의 설계 결정과 개발 규칙을 찾고 유지하는 문서입니다. 제품 정책은 [공용 정책 레포](https://github.com/YAPP-admin/yapp-plus-policy)에서 관리하고, 이 Wiki에는 복사하지 않고 정책 ID로 참조합니다. 현재 적용되는 규칙은 분야별 문서에, 변경 이유와 이전 결정은 [결정 기록](decisions.md)에 둡니다. 코드와 문서의 실제 상태가 다르면 변경 작업에서 함께 바로잡습니다.

Android 플랫폼의 약칭은 `AN`입니다. Android 담당 하위 이슈 제목은 `[AN]` 접두어를 사용합니다. [DEC-0134](decisions.md#dec-0134--android-플랫폼-약칭을-an으로-통일).

| 분야 | 기준 문서 |
| --- | --- |
| 제품 정책·회원·출석·알림·게시판·커뮤니티·용어 | [공용 정책 README의 키워드 표](https://github.com/YAPP-admin/yapp-plus-policy#읽을-파일) |
| 확인 당시 서버 계약과 Android 미반영 범위 | [서버 연결 확인 기록](server-integration-notes.md) |
| 계층 책임과 의존성 | [아키텍처](architecture.md) |
| 모듈 상태와 파일 배치 | [모듈 구조](module-structure.md) |
| 디자인시스템 공통 컴포넌트 | [공통 컴포넌트](design-system-components.md) |
| 화면·상태·데이터 접근 패턴 | [설계 패턴](design-patterns.md) |
| Kotlin·Gradle Kotlin 작성 규칙 | [코딩 컨벤션](coding-conventions.md) |
| 디자인시스템 타이포그래피 | [디자인시스템](design-system.md) |
| 정책 변경의 근거와 이력 | [결정 기록](decisions.md) |
| 미확정 지식과 승격 절차 | [지식 후보함](inbox/README.md) |
| 브랜치·PR·라벨·변경량 | [CONTRIBUTING.md](../../CONTRIBUTING.md) |
| 기계가 읽는 서식 설정 | [.editorconfig](../../.editorconfig) |

## 연결된 외부 문서

- [Android](https://github.com/YAPP-admin/yapp-plus-android), [iOS 셸·회원 웹](https://github.com/YAPP-admin/yapp-plus-frontend), [서버](https://github.com/YAPP-admin/yapp-plus-backend). iOS 비교는 사용자 확인에 따라 `yapp-plus-frontend`를 사용합니다.

- [Yapp+ Notion](https://app.notion.com/p/3e20f436649f8019b68ce3823a7beeee) — YAPP+ 관련 문서 모음.

[AGENTS.md](../../AGENTS.md)는 에이전트 작업 절차, `.agents/skills/`는 작업별 적용 안내입니다. 이 두 곳과 README는 Wiki 규칙을 반복 정의하지 않고 연결합니다. `settings.gradle.kts`와 소스 코드는 구현 상태를 확인하는 근거입니다. 문서와 구현이 어긋나면 확정된 정책과 실제 코드를 확인해 같은 변경에서 정리합니다.

## Figma·Notion 원본 확인

작업 시작 시 `.policy/`를 `pull --ff-only`로 갱신하고 README의 키워드 표로 파일을 선택합니다. 제품 동작은 공용 정책이 기준이며 기존 Wiki·명세·코드와 다르면 정책을 따르고 차이를 알립니다. 정책에 없거나 요청이 정책과 충돌하면 구현 전에 확인합니다. Notion 원문 대조가 필요하면 정책 레포가 연결한 원문을 확인하고, 원문과의 차이는 공용 레포에서 갱신합니다.

1. 사용자에게 보이는 UI와 제품 동작을 바꾸기 전에 해당 상태의 [Figma 프레임](https://www.figma.com/design/LUFGoDnVmwJT43QhecBI8x/YAPP-?node-id=9-58487)과 [공용 정책](https://github.com/YAPP-admin/yapp-plus-policy)의 해당 정책 ID·반영 상태·확인 항목을 확인합니다. API 동작을 바꾸는 경우 해당 사용자 API 계약도 확인합니다. 각 원본의 링크와 확인한 화면·상태 또는 정책 항목을 작업 기록에 남깁니다.
2. 기능의 대상·조건·결과는 확정된 정책과 API에서 확인합니다. 버튼 유무·위치·문구, 기본·선택·비활성·로딩·오류 상태의 표현은 해당 Figma 프레임이나 명시적으로 승인된 화면 결정에서 확인합니다. 거리 조회 기능이 승인됐더라도 홈 카드의 버튼, 결과 행, 재확인 버튼은 각각 화면 근거를 확인합니다.
3. 원본에 세부사항이 없거나 원본끼리 어긋나면 확인된 내용과 미확인 항목을 기록합니다. 사용자에게 해당 결정만 확인하고, 근거가 갖춰진 작업은 계속합니다. 접근 불가 문서는 확인 범위와 함께 명시합니다. 로컬 Wiki와 기존 코드는 이전 결정과 현재 구현을 비교할 때 사용합니다.
4. QA·리뷰에서는 실제 Android 화면을 해당 프레임의 같은 상태와 나란히 확인합니다. 동작은 정책과 테스트에 대조하고, 예외의 승인 근거와 미검증 범위를 남깁니다. 사용자에게 보이는 화면이나 상태를 변경한 PR에는 이 근거와 검증 결과를 적습니다.
5. 로컬 Figma와 앱을 대조하는 디자인 QA는 Figma Desktop을 computer use로 탐색하며 프레임을 하나씩 확인합니다. 설치 앱의 버전·빌드 출처와 기기 크기·배율을 기록하고 같은 상태를 짝지어 비교합니다. 공용 정책 README는 별도 표시 없는 앱 정책을 Android와 iOS 모두에 적용하므로 `[앱-iOS]` 태그만으로 Android 적용을 보류하지 않습니다. 원문과 후속 댓글의 최종 요청을 확인하고 실제 Android 반영 여부를 판정합니다. Preview·테스트 렌더링은 설치 앱 관찰과 구분하고, 잘린 캡처·로딩 상태를 빈 화면의 근거로 쓰지 않습니다. 사용자에게 adb 사용이 허용된 Android 실기기는 화면 조작·캡처·정보 조회에 adb를 사용할 수 있습니다. 확인되지 않은 상태는 이유와 함께 미검증으로 남깁니다. 적용 예시는 [2026-11-30 디자인 QA](https://github.com/YAPP-admin/yapp-plus-android/blob/47877d9d33815b7d89ae5e1ae70baefef211791c/docs/qa/2026-11-30-design-qa.md), 결정은 [DEC-0100](decisions.md#dec-0100--로컬-figma와-실제-앱을-같은-상태로-대조하는-디자인-qa)을 참고합니다.

## 세션에서 정책을 갱신하는 방법

Codex는 이 저장소에서 작업할 때 아래 절차를 수행합니다. 대화 밖에서 실행되는 자동 수집기가 아니며, 세션에서 합의한 내용을 작업 문서에 반영하는 절차입니다.

1. 사용자에게서 새 정책, 변경, 폐기가 **명확히 확정**되었는지 확인합니다. 제안·질문·예시·다른 프로젝트의 규칙은 확정 정책으로 기록하지 않습니다. 확정 전 재사용 지식은 [후보함](inbox/README.md)에 기록할 수 있습니다. 제품 정책이 없거나 확인이 필요하면 공용 정책의 확인 항목을 읽고 필요한 정보만 묻습니다. API 계약은 서버 문서에서 확인합니다.
2. 기존 Wiki 규칙과 [결정 기록](decisions.md)을 검색합니다. 같은 규칙이 있으면 새 문서를 늘리기보다 해당 분야 문서를 고칩니다. 정책이 적용되는 모듈, API, 화면, 문서의 영향을 확인합니다.
3. 제품 정책은 공용 정책 레포에서 갱신하고 Android 문서에는 정책 ID·구현 차이·검증 결과만 적습니다. `[미반영]` 정책을 구현하면 공용 레포의 반영 상태도 갱신하며 다른 플랫폼·서버가 남아 있으면 표시는 유지합니다. Android 개발 규칙은 현재 규칙을 담은 분야별 문서를 갱신하고, 결정 기록에 날짜(Asia/Seoul), 결정·이유·근거, 바뀐 문서, 대체한 결정 ID를 남깁니다. 이전 결정은 지우지 않습니다. 이슈가 있으면 연결하고, 세션 합의만 근거라면 그렇게 표시합니다. 민감 정보와 개인 대화 원문은 옮기지 않습니다.
4. 구현이 필요한 결정은 코드·검증과 함께 처리합니다. 구현 전 결정이라면 문서에 적용 상태를 분명히 적습니다. 모듈 상태가 바뀌면 [모듈 구조](module-structure.md), `AGENTS.md`, `README.md`도 맞춥니다.
5. PR을 만들기 전에 `python3 scripts/check_wiki.py`로 형식·링크·후보 상태를 확인하고 규칙과 기록의 의미가 일치하는지 검토합니다. PR 본문에 정책 문서와 결정 ID를 적습니다. 정책 결정이 없었던 작업은 기록을 억지로 추가하지 않습니다.

기존 승인 규칙은 [#3](https://github.com/YAPP-admin/yapp-plus-android/issues/3)과 [PR #4](https://github.com/YAPP-admin/yapp-plus-android/pull/4)를 기준으로 옮겼습니다. Android 개발 규칙의 새 결정은 해당 분야 문서와 기록을 같은 PR에서 변경합니다. 과거 제품 정책 결정은 이력이며 현재 공용 정책보다 우선하지 않습니다.
