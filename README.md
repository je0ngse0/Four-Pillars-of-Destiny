# KakaoTalk Saju Bot MVP

Java + Spring Boot 기반 카카오톡 사주 챗봇 MVP입니다.

## Features

- Kakao 챗봇 스킬 Webhook: `POST /kakao/skill`
- 메뉴:
  - 오늘의 운세
  - 이달의 운세
  - 나의 전체적인 사주
  - 궁합
  - 내 미래의 배우자
- 생년월일시는 저장하지 않고 요청 중 메모리에서만 사용합니다.
- `궁합`, `내 미래의 배우자`는 설정으로 유료 기능 전환이 가능하게 분리했습니다.

## Run

```bash
mvn spring-boot:run
```

## Kakao Skill

카카오 챗봇 관리자센터에서 스킬 서버 URL을 아래처럼 연결합니다.

```text
POST https://your-domain.example/kakao/skill
```

사용자 입력 예시:

```text
오늘의 운세 1998-03-12 14:30 여자 양력
1998년 3월 12일 오후 2시 30분 남자
궁합 1998-03-12 14:30 여자 양력 / 1997-11-02 08:10 남자 양력
```

## Notes

MVP 계산기는 천간/지지/오행 균형을 deterministic하게 산출합니다. 전문 만세력 수준의 절기 보정, 음력-양력 변환, 지역별 시각 보정은 `SajuCalculator`를 교체해 확장하세요.
