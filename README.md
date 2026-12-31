# 개발자 데일리 학습 프로그램

개발 기술과 개인 학습 주제를 매일 공부할 수 있도록 하루치 학습 자료를 만드는 Spring Boot 프로젝트입니다. 하루치 자료에는 **개발 주제와 퀴즈, 개인 학습 주제와 퀴즈, 개발 용어 설명**이 각각 하나씩 들어갑니다. 각 퀴즈에는 질문, 선지 4개, 정답 선지 ID, 선지별 해설을 담도록 설계했습니다.

## 개발 현황 · 2026-12-31

| 구분           | 구현 내용                                                                                                                                                                                                                                                                                                                                 |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 설정 | Java 21, Spring Boot 4.2.0, Gradle Wrapper 9.9.2, Spring MVC, Thymeleaf, Spring Data JPA, MySQL을 사용합니다. |
| 생성 응답 모델 | `GenerationResult`는 두 학습 주제와 개발 용어를, `Quiz`와 `QuizOption`은 문제와 선지를 담습니다.                                                                                                                                                                                                                                          |
| JSON 파싱 | `GenerationService.GenerationDailyStudy()`는 실행용 샘플 JSON을 클래스패스에서 읽고, `parseAndValidate()`를 통해 `GenerationResult`로 변환한 뒤 응답 전체를 검증합니다. |
| 학습 자료 검증 | `GenerationValidator.validateResult()`는 개발 학습, 개인 학습, 개발 용어가 모두 있는지 확인합니다. 학습 항목의 주제·설명·개념키와 개발 용어의 이름·설명·개념키를 검사합니다. 개념키는 `http.idempotency`, `db.connection-pool`처럼 소문자 영문과 숫자로 구성된 두 부분을 점으로 연결하며, 각 부분의 단어는 하이픈으로 연결할 수 있습니다. |
| 퀴즈 검증      | `GenerationValidator.validateQuiz()`는 질문, 선지 4개, 정답 ID를 확인합니다. 선지 ID는 1부터 4까지 한 번씩 나타나야 하며, 문구와 해설은 필수입니다. 앞뒤 공백을 제거한 선지 문구의 중복과 정답 ID가 같은 퀴즈의 선지를 가리키는지도 검사합니다. 검증 실패 시 `IllegalArgumentException`을 던집니다.                                       |
| 프롬프트 | `prompt/daily-study.txt`에 한국어 학습 자료의 JSON 형식, 개념키, 선지·정답·해설 작성 규칙을 정의했습니다. `GenerationService.buildDailyStudyPrompt()`가 `samples/sample-generation.json`을 예시로 삽입합니다. |
| OpenAI API | `OpenAiStudyGenerator`가 Responses API(`/v1/responses`)를 호출하고, 완료된 응답에서 JSON을 꺼내 `parseAndValidate()`에 넘깁니다. |
| 웹 화면 | `GET /study`는 서울 기준 오늘 날짜로 DB를 조회합니다. 오늘치가 없으면 `DailyStudyCreationService`가 생성·검증된 자료를 저장한 뒤 DB에서 다시 읽어 `study.html`로 전달합니다. 자료가 있으면 DB에서 바로 읽습니다. |
| 퀴즈 응답 및 채점 | 두 퀴즈 폼은 학습 날짜와 선택한 선지 ID를 제출합니다. `POST /study/answer`, `POST /study/user/answer`는 제출한 날짜의 DB 자료를 조회해 정답 선지 번호와 비교합니다. |
| 해설 및 응답 상태 유지 | `@SessionAttributes`의 `quizProgress`에 학습 날짜와 두 퀴즈의 선택·채점 결과를 보관합니다. 같은 날짜의 다른 퀴즈를 제출해도 앞선 결과를 유지하고, 다른 날짜의 자료를 처리할 때 진행 상태를 새로 시작합니다. 정답이면 모든 선지의 해설을 표시합니다. |
| DB 연동 및 테이블 | MySQL에 연결하고 `ddl-auto: update`를 설정해 하루치 학습 자료, 학습 내용, 퀴즈, 선지, 개발 용어에 대응하는 Entity와 테이블 5개를 구성했습니다. 날짜, 학습 유형, 선지 번호의 중복을 제약 조건으로 관리합니다. |
| DB 저장 | Entity별 `JpaRepository`와 `DailyStudySaveService.saveDailyStudy()`를 구현했습니다. 날짜 중복 여부를 확인하고 응답을 검증한 후 하루치 자료와 관련 Entity를 하나의 트랜잭션으로 저장합니다. |
| DB 조회 | `DailyStudyQueryService.findByStudyDate()`는 학습 내용, 퀴즈, 선지, 개발 용어를 읽기 전용 트랜잭션으로 조회하고, 선지를 번호순으로 조립해 `GenerationResult`를 반환합니다. |
| 테스트 | 생성 응답 검증과 샘플의 DB 저장·재조회를 검증합니다. 2026-12-31에는 실제 OpenAI 응답을 검증·저장한 뒤 DB에서 다시 읽어 비교하는 통합 테스트가 통과했습니다. `/study` 접속으로 오늘치가 표시되고 MySQL에 저장되는 것도 확인했습니다. |

## 다음 작업

1. **달력형 홈과 생성 대기 화면**. `/`에서 월별 달력을 표시합니다. 오늘은 `/study`에 연결하고, 생성 대기 중에는 달력 화면에서 진행 중임을 표시합니다. 과거 날짜의 자료는 DB에서 조회하고, 기록이 없는 과거 날짜에는 빈 상태를 표시합니다. 미래 날짜는 선택할 수 없게 합니다.
2. **기본 UI 구성**. 달력과 학습 화면의 레이아웃을 잡고, 대기·실패 상태도 화면에서 구분할 수 있도록 구성합니다. [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill)

후속 작업으로 개발 학습 주제를 카테고리로 좁혀 선택할 수 있게 하고, 개인 학습에는 주제 입력 칸을 추가합니다. 개인 학습 생성은 입력 범위와 길이, 요청 횟수, 기존 자료 재사용 기준을 먼저 정해 비학습 요청과 반복 호출을 제한하는 방향으로 설계합니다. 개념키 중복 관리와 예약 실행도 후속 과제입니다.

## 학습 화면 처리 흐름

```mermaid
flowchart TD
    GET["GET /study · 서울 기준 오늘 날짜"] --> FIND{"오늘치가 MySQL에 있는가?"}
    FIND -->|있음| RESULT["DB 조회 · GenerationResult 조립"]
    FIND -->|없음| OPENAI["프롬프트와 예시로 OpenAI Responses API 호출"]
    OPENAI --> VALIDATE["JSON 파싱과 검증"]
    VALIDATE --> SAVE["하루치 자료 DB 저장"]
    SAVE --> RESULT
    RESULT --> HTML["study.html"]
    POST["퀴즈 POST · 폼에 담긴 날짜와 선지 ID"] --> LOAD["제출 날짜의 자료를 DB에서 조회"]
    LOAD --> GRADE["정답 번호 비교 및 날짜별 세션 상태 갱신"]
    GRADE --> HTML
```

## DB 저장 구조

```mermaid
erDiagram
    daily_study ||--|{ study_content : contains
    daily_study ||--|| development_term : contains
    study_content ||--|| quiz : has
    quiz ||--|{ quiz_option : has
```

| 테이블 | 역할 | 하루치 저장 건수 |
| --- | --- | ---: |
| `daily_study` | 학습 날짜와 생성 시각 | 1 |
| `study_content` | 개발·개인 학습의 주제, 개념키, 설명 | 2 |
| `quiz` | 질문과 정답 선지 번호 | 2 |
| `quiz_option` | 선지 번호, 문구와 해설 | 8 |
| `development_term` | 개발 용어의 이름, 개념키, 설명 | 1 |

`GenerationResult`와 퀴즈 record는 생성 응답 모델로 사용하고, DB용 Entity는 별도로 관리합니다. `DailyStudySaveService`는 저장 전 날짜 중복과 응답 유효성을 검사하고 관련 Entity를 `@Transactional`로 한 번에 저장합니다.

## 프로젝트 구조

```mermaid
flowchart TD
    root["저장소 루트"] --> readme["README.md"]
    root --> config["Gradle 설정과 실행 스크립트"]
    root --> wrapper["gradle/wrapper"]
    root --> src["src"]
    src --> main["main"]
    src --> test["test"]
    main --> generation["generation · 프롬프트, API 호출 및 응답 검증"]
    main --> quiz["quiz · 퀴즈 모델"]
    main --> study["study · 웹 요청 처리 및 학습 자료 저장"]
    study --> entity["entity · DB 매핑"]
    study --> repository["repository · DB 접근"]
    study --> service["service · 생성 및 DB 저장·조회"]
    main --> resources["resources · 프롬프트, 실행용 샘플과 HTML"]
    test --> tests["GenerationServiceTest.java"]
    test --> saveTest["DailyStudySaveServiceTest.java"]
    test --> aiTest["OpenAiStudyGeneratorTest.java"]
    test --> fixture["sample-generation.json"]
```

아래 경로는 `build.gradle`이 있는 저장소 루트 기준입니다.

| 경로                                     | 파일 및 역할                                                                                                                                                                                                                                                                                         |
| ---------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 루트                            | `README.md` · 프로젝트 안내<br>`build.gradle` · 빌드와 의존성 설정<br>`settings.gradle` · Gradle 프로젝트 이름<br>`gradlew`, `gradlew.bat` · Gradle 실행 스크립트<br>`.gitattributes`, `.gitignore` · Git 설정                                                                                       |
| `gradle/wrapper/`                        | `gradle-wrapper.jar`, `gradle-wrapper.properties` · Wrapper 실행 및 Gradle 버전 설정                                                                                                                                                                                                                 |
| `src/main/java/com/devstudy/`            | `DevstudyAlldayApplication.java` · Spring Boot 실행 클래스                                                                                                                                                                                                                                           |
| `src/main/java/com/devstudy/generation/` | `GenerationResult.java` · 하루치 생성 응답 모델<br>`GenerationService.java` · 샘플 JSON 로딩, 프롬프트 조립 및 응답 검증<br>`OpenAiStudyGenerator.java` · Responses API 호출과 응답 JSON 추출<br>`GenerationValidator.java` · 학습 항목, 개발 용어, 개념키, 퀴즈 검증<br>`TopicSelector.java` · DB 게시 이력 기반 주제 선정 예정<br>`DailyScheduler.java` · 정해진 시각에 실행 예정 |
| `src/main/java/com/devstudy/quiz/`       | `Quiz.java` · 퀴즈 모델<br>`QuizOption.java` · 선지 모델                                                                                                                                                                                                                                             |
| `src/main/java/com/devstudy/study/` | `StudyController.java` · 오늘 학습 자료 표시, 개발·개인 학습 채점, 세션 상태 유지 |
| `src/main/java/com/devstudy/study/entity/` | `DailyStudy.java`, `StudyContent.java`, `QuizEntity.java`, `QuizOptionEntity.java`, `DevelopmentTerm.java` · JPA Entity |
| `src/main/java/com/devstudy/study/repository/` | Entity별 Repository 5개 · MySQL에 저장하고 조회하는 인터페이스 |
| `src/main/java/com/devstudy/study/service/` | `DailyStudyCreationService.java` · 날짜별 조회 및 미등록 자료 생성<br>`DailyStudySaveService.java` · DB 저장<br>`DailyStudyQueryService.java` · 날짜별 DB 조회 및 화면용 객체 조립 |
| `src/main/resources/` | `application.yaml` · Spring Boot 설정<br>`prompt/daily-study.txt` · 생성 프롬프트<br>`samples/sample-generation.json` · 실행용 학습 자료 샘플<br>`templates/study.html` · 학습 자료, 퀴즈, 채점 결과 및 선지별 해설 표시 |
| `src/test/java/com/devstudy/generation/` | `GenerationServiceTest.java` · 정상 JSON 처리, 필수 항목과 개념키 형식, 선지와 정답 ID 검증 테스트<br>`OpenAiStudyGeneratorTest.java` · 실제 OpenAI 생성과 MySQL 저장·재조회 검증                                                                                                                                                                                                   |
| `src/test/java/com/devstudy/study/service/` | `DailyStudySaveServiceTest.java` · 샘플 JSON의 MySQL 저장 및 재조회 통합 테스트 |
| `src/test/resources/` | `sample-generation.json` · 하루치 생성 응답 샘플 |

## 로컬 설정

MySQL에서 `devstudy_allday` 데이터베이스를 만들고, 저장소 루트에 `application-secret.yaml`을 작성합니다.

```yaml
spring:
  datasource:
    username: "MySQL 계정"
    password: "MySQL 비밀번호"

openai:
  api-key: "OpenAI API 키"
  model: "gpt-6.2-sol"
```

`application.yaml`은 이 파일을 `file:./application-secret.yaml`로 읽습니다. 비밀 설정 파일은 `.gitignore`에 등록되어 있으며, 로컬 개발 시 `ddl-auto: update`로 Entity에 맞춰 테이블을 생성합니다.

## 웹 실행

저장소 루트의 PowerShell에서 서버를 실행한 뒤 [http://localhost:8080/study](http://localhost:8080/study)에 접속합니다.

```powershell
.\gradlew.bat bootRun
```

서울 기준 오늘치가 DB에 없으면 첫 접속에서 API를 호출하고 저장이 끝난 뒤 화면을 렌더링합니다. 생성 중에는 브라우저가 응답을 기다립니다. 이후 접속과 정답 제출은 저장한 자료를 사용합니다.

서버를 종료하려면 `Ctrl + C`를 누릅니다.

## 테스트 실행

저장소 루트의 PowerShell에서 실행합니다.

```powershell
.\gradlew.bat test --tests "com.devstudy.generation.GenerationServiceTest"
```

`GenerationServiceTest`에는 정상 응답 1개와 잘못된 입력 13개를 다루는 JUnit 테스트가 있습니다. 2026-12-21 실행 결과 14개 모두 통과했습니다.

MySQL이 실행된 상태에서 저장·재조회 통합 테스트를 실행합니다.

```powershell
.\gradlew.bat test --tests "com.devstudy.study.service.DailyStudySaveServiceTest"
```

`DailyStudySaveServiceTest`는 날짜 `2099-01-01`로 샘플을 저장한 뒤 다시 조회하고, 원본과 복원한 `GenerationResult`를 비교합니다. 정답 번호, 선지 순서 및 해설까지 포함해 검증하며 테스트 종료 시 롤백합니다. 2026-12-30 전체 실행 결과 15개가 모두 통과했습니다.

실제 OpenAI 호출까지 검사하려면 MySQL과 API 설정을 준비한 뒤 아래 명령을 실행합니다. 이 테스트는 `RUN_OPENAI_TEST=true`일 때 실행되며 API 크레딧을 사용합니다.

```powershell
$env:RUN_OPENAI_TEST = "true"
try {
    .\gradlew.bat test --tests "com.devstudy.generation.OpenAiStudyGeneratorTest"
} finally {
    Remove-Item Env:RUN_OPENAI_TEST
}
```

`OpenAiStudyGeneratorTest`는 `2099-01-02`의 자료를 생성·검증·저장하고, 영속성 컨텍스트를 비운 뒤 MySQL에서 다시 읽어 생성 결과와 비교합니다. 테스트 종료 시 롤백합니다.
