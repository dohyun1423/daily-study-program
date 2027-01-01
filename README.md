# 개발자 데일리 학습 프로그램

개발 기술과 개인 학습 주제를 매일 공부할 수 있도록 하루치 학습 자료를 만드는 Spring Boot 프로젝트입니다. 하루치 자료에는 **개발 주제와 퀴즈, 개인 학습 주제와 퀴즈, 개발 용어 설명**이 각각 하나씩 들어갑니다. 각 퀴즈에는 질문, 선지 4개, 정답 선지 ID, 선지별 해설을 담도록 설계했습니다.

## 개발 현황 · 2027-01-01

| 구분           | 구현 내용                                                                                                                                                                                                                                                                                                                                 |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 설정 | Java 21, Spring Boot 4.2.0, Gradle Wrapper 9.9.2, Spring MVC, Thymeleaf, Spring Data JPA, MySQL을 사용합니다. |
| 생성 응답 모델 | `GenerationResult`는 두 학습 주제와 개발 용어를, `Quiz`와 `QuizOption`은 문제와 선지를 담습니다.                                                                                                                                                                                                                                          |
| JSON 파싱 | `GenerationService.GenerationDailyStudy()`는 실행용 샘플 JSON을 클래스패스에서 읽고, `parseAndValidate()`를 통해 `GenerationResult`로 변환한 뒤 응답 전체를 검증합니다. |
| 학습 자료 검증 | `GenerationValidator.validateResult()`는 개발 학습, 개인 학습, 개발 용어가 모두 있는지 확인합니다. 학습 항목의 주제·설명·개념키와 개발 용어의 이름·설명·개념키를 검사합니다. 개념키는 `http.idempotency`, `db.connection-pool`처럼 소문자 영문과 숫자로 구성된 두 부분을 점으로 연결하며, 각 부분의 단어는 하이픈으로 연결할 수 있습니다. |
| 퀴즈 검증      | `GenerationValidator.validateQuiz()`는 질문, 선지 4개, 정답 ID를 확인합니다. 선지 ID는 1부터 4까지 한 번씩 나타나야 하며, 문구와 해설은 필수입니다. 앞뒤 공백을 제거한 선지 문구의 중복과 정답 ID가 같은 퀴즈의 선지를 가리키는지도 검사합니다. 검증 실패 시 `IllegalArgumentException`을 던집니다.                                       |
| 프롬프트 | `prompt/daily-study.txt`에 한국어 학습 자료의 JSON 형식, 개념키, 선지·정답·해설 작성 규칙을 정의했습니다. `GenerationService.buildDailyStudyPrompt()`가 `samples/sample-generation.json`을 예시로 삽입합니다. |
| OpenAI API | `OpenAiStudyGenerator`가 Responses API(`/v1/responses`)를 호출하고, 완료된 응답에서 JSON을 꺼내 `parseAndValidate()`에 넘깁니다. |
| 학습 달력 | `GET /`에서 월별 달력을 엽니다. `?month=YYYY-MM`으로 이동하면 해당 월에 자료가 저장된 날짜만 조회합니다. 다른 달에서는 오늘 자료의 존재 여부도 확인합니다. |
| 날짜별 학습 | `GET /study`는 서울 기준 오늘 자료를 조회하고, 없으면 생성·검증 후 저장합니다. `?date=YYYY-MM-DD`로 과거 날짜를 열면 DB에서 조회합니다. 자료가 없는 과거 날짜는 404, 미래 날짜는 400을 반환합니다. |
| 생성 대기 | 달력에서 오늘 자료가 없을 때 `POST /study/prepare`를 호출합니다. 준비 중에는 두 진입점의 중복 클릭을 막고, 실패하면 다시 시도할 수 있습니다. |
| 반응형 화면 | PC에서는 달력과 오늘 학습을 좌우에 배치하고, 학습 화면에서는 두 퀴즈를 나란히 표시합니다. 좁은 화면에서는 한 열로 정렬합니다. |
| 퀴즈 응답 및 채점 | 두 퀴즈 폼은 학습 날짜와 선택한 선지 ID를 제출합니다. `POST /study/answer`, `POST /study/user/answer`는 제출한 날짜의 DB 자료를 조회해 정답 선지 번호와 비교합니다. |
| 해설 및 응답 상태 유지 | `@SessionAttributes`의 `quizProgress`에 학습 날짜와 두 퀴즈의 선택·채점 결과를 보관합니다. 같은 날짜의 다른 퀴즈를 제출해도 앞선 결과를 유지하고, 다른 날짜의 자료를 처리할 때 진행 상태를 새로 시작합니다. 정답이면 모든 선지의 해설을 표시합니다. |
| DB 연동 및 테이블 | MySQL에 연결하고 `ddl-auto: update`를 설정해 하루치 학습 자료, 학습 내용, 퀴즈, 선지, 개발 용어에 대응하는 Entity와 테이블 5개를 구성했습니다. 날짜, 학습 유형, 선지 번호의 중복을 제약 조건으로 관리합니다. |
| DB 저장 | Entity별 `JpaRepository`와 `DailyStudySaveService.saveDailyStudy()`를 구현했습니다. 날짜 중복 여부를 확인하고 응답을 검증한 후 하루치 자료와 관련 Entity를 하나의 트랜잭션으로 저장합니다. |
| DB 조회 | `DailyStudyQueryService.findByStudyDate()`는 학습 내용, 퀴즈, 선지, 개발 용어를 읽기 전용 트랜잭션으로 조회하고, 선지를 번호순으로 조립해 `GenerationResult`를 반환합니다. |
| 테스트 | 2027-01-01에 응답 검증 14개와 MySQL 저장·재조회 1개가 통과했습니다. 실제 OpenAI 호출 테스트는 2026-12-31에 통과했고, 이번 검증에서는 제외했습니다. |

## 다음 작업

1. 개발 학습에서 관심 분야를 선택하고 해당 범위 안에서 문제를 생성합니다.
2. 개인 학습 주제를 입력받기 전에 허용 범위와 길이, 요청 횟수, 기존 자료 재사용 기준을 정합니다.
3. 개념키 중복 관리와 예약 실행을 설계합니다.

## 학습 화면 처리 흐름

```mermaid
flowchart TD
    HOME["GET / · 월별 학습 달력"] --> DATE{"선택한 날짜"}
    DATE -->|저장된 과거 날짜| LOAD["선택 날짜의 자료 조회"]
    DATE -->|오늘| EXISTS{"오늘 자료가 있는가?"}
    EXISTS -->|있음| LOAD
    EXISTS -->|없음| PREPARE["POST /study/prepare · 대기 안내 및 중복 클릭 방지"]
    PREPARE --> CREATE["오늘 자료 조회 후 필요할 때만 생성·검증·저장"]
    CREATE -->|204| LOAD
    CREATE -->|실패| RETRY["달력에서 오류 안내 및 재시도"]
    LOAD --> HTML["학습 화면"]
    HTML --> POST["개발 또는 개인 퀴즈 제출"]
    POST --> GRADE["제출 날짜의 DB 자료로 채점 및 세션 갱신"]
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
    main --> resources["resources · 프롬프트, 샘플, 템플릿과 정적 파일"]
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
| `src/main/java/com/devstudy/study/` | `HomeController.java` · 월별 달력 구성<br>`StudyController.java` · 날짜별 학습 조회, 오늘 자료 준비, 퀴즈 채점과 세션 관리 |
| `src/main/java/com/devstudy/study/entity/` | `DailyStudy.java`, `StudyContent.java`, `QuizEntity.java`, `QuizOptionEntity.java`, `DevelopmentTerm.java` · JPA Entity |
| `src/main/java/com/devstudy/study/repository/` | Entity별 Repository 5개 · MySQL에 저장하고 조회하는 인터페이스 |
| `src/main/java/com/devstudy/study/service/` | `DailyStudyCreationService.java` · 날짜별 조회 및 미등록 자료 생성<br>`DailyStudySaveService.java` · DB 저장<br>`DailyStudyQueryService.java` · 날짜별 DB 조회 및 화면용 객체 조립 |
| `src/main/resources/` | `application.yaml` · Spring Boot 설정<br>`prompt/daily-study.txt` · 생성 프롬프트<br>`samples/sample-generation.json` · 실행용 학습 자료 샘플 |
| `src/main/resources/templates/` | `home.html` · 달력과 오늘 학습<br>`study.html` · 학습 화면과 개발 용어<br>`quiz.html` · 두 퀴즈의 공통 폼과 해설 |
| `src/main/resources/static/` | `css/app.css` · 공통 스타일<br>`js/home.js` · 생성 대기와 재시도<br>`images/notebook.svg` · 오늘 학습 일러스트 |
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

저장소 루트의 PowerShell에서 서버를 실행한 뒤 [학습 달력](http://localhost:8080/)을 엽니다.

```powershell
.\gradlew.bat bootRun
```

- **오늘 학습**은 오늘 날짜 칸이나 **오늘 학습 열기** 버튼으로 시작합니다. 새로운 자료를 준비하는 동안 달력에 안내가 표시됩니다.
- **저장된 학습**은 달력에 청록색 점으로 표시합니다. 점은 학습 자료의 저장 여부를 뜻합니다. 과거 기록을 열면 해당 날짜의 문제로 채점하며, 상단의 **학습 달력**을 누르면 그 달로 돌아갑니다.
- 기록이 없는 과거 날짜와 미래 날짜는 선택할 수 없습니다.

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

`DailyStudySaveServiceTest`는 날짜 `2099-01-01`로 샘플을 저장한 뒤 다시 조회하고, 원본과 복원한 `GenerationResult`를 비교합니다. 정답 번호, 선지 순서 및 해설까지 포함해 검증하며 테스트 종료 시 롤백합니다.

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
