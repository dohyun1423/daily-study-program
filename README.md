# 개발자 데일리 학습 프로그램

개발 기술과 개인 학습 주제를 매일 공부할 수 있도록 하루치 학습 자료를 만드는 Spring Boot 프로젝트입니다. 하루치 자료에는 **개발 주제와 퀴즈, 개인 학습 주제와 퀴즈, 개발 용어 설명**이 각각 하나씩 들어갑니다. 각 퀴즈에는 질문, 선지 4개, 정답 선지 ID, 선지별 해설을 담도록 설계했습니다.

## 개발 현황 · 2026-12-22

| 구분           | 구현 내용                                                                                                                                                                                                                                                                                                                                 |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 설정 | Java 21, Spring Boot 4.2.0, Gradle Wrapper 9.9.2, Spring MVC, Thymeleaf를 사용합니다. |
| 생성 응답 모델 | `GenerationResult`는 두 학습 주제와 개발 용어를, `Quiz`와 `QuizOption`은 문제와 선지를 담습니다.                                                                                                                                                                                                                                          |
| JSON 파싱 | `GenerationService.GenerationDailyStudy()`는 실행용 샘플 JSON을 클래스패스에서 읽고, `parseAndValidate()`를 통해 `GenerationResult`로 변환한 뒤 응답 전체를 검증합니다. |
| 학습 자료 검증 | `GenerationValidator.validateResult()`는 개발 학습, 개인 학습, 개발 용어가 모두 있는지 확인합니다. 학습 항목의 주제·설명·개념키와 개발 용어의 이름·설명·개념키를 검사합니다. 개념키는 `http.idempotency`, `db.connection-pool`처럼 소문자 영문과 숫자로 구성된 두 부분을 점으로 연결하며, 각 부분의 단어는 하이픈으로 연결할 수 있습니다. |
| 퀴즈 검증      | `GenerationValidator.validateQuiz()`는 질문, 선지 4개, 정답 ID를 확인합니다. 선지 ID는 1부터 4까지 한 번씩 나타나야 하며, 문구와 해설은 필수입니다. 앞뒤 공백을 제거한 선지 문구의 중복과 정답 ID가 같은 퀴즈의 선지를 가리키는지도 검사합니다. 검증 실패 시 `IllegalArgumentException`을 던집니다.                                       |
| 웹 화면 | `StudyController`는 `GET /study` 요청을 받아 `GenerationService`를 호출하고, 검증된 결과를 `Model`의 `study` 속성에 담아 `study.html`로 전달합니다. Thymeleaf로 두 학습 주제의 제목·설명·질문·선지와 개발 용어의 이름·설명을 출력합니다. |
| 퀴즈 응답 및 채점 | 개발 학습과 개인 학습의 선지를 라디오 버튼으로 표시하며, 각각 `POST /study/answer`, `POST /study/user/answer`로 선택한 선지 ID를 전달합니다. Controller에서 `correctOptionId`와 비교해 정답·오답 결과를 화면에 반환합니다. |
| 해설 및 응답 상태 유지 | `study.html`은 제출한 선지를 유지하고, 정답 제출 시에만 4개 선지의 해설과 정답 표시를 보여줍니다. `@SessionAttributes`에 두 퀴즈의 선택 ID와 채점 결과를 등록해 다른 퀴즈를 제출해도 이전 상태를 유지하도록 구성했습니다. |
| 테스트 | 생성 응답 검증 JUnit 테스트 14개가 2026-12-21에 통과했습니다. 샘플 학습 화면 출력과 정답·오답 표시를 수동으로 확인했습니다. |

다음 작업은 하루치 생성 결과를 조회와 채점 요청에서 재사용하는 흐름을 정리하고, 프롬프트와 출력 예시를 기반으로 실제 AI 생성 API를 연동하는 것입니다. 새 학습 자료가 시작될 때 채점 세션 초기화, 학습 이력 저장, 개념키 중복 관리 및 예약 실행은 후속 단계입니다.

## 학습 화면 처리 흐름

```mermaid
flowchart LR
    A["GET /study"] --> B["StudyController"]
    B --> C["GenerationDailyStudy()"]
    S["sample-generation.json"] --> C
    C --> D["JSON 파싱 및 검증"]
    D --> E["GenerationResult"]
    E --> F["Model의 study 속성"]
    F --> G["Thymeleaf study.html"]
    G --> H["HTML 응답"]
    H --> I["선지 선택 및 제출"]
    I --> J["POST /study/answer 또는 /study/user/answer"]
    J --> K["StudyController · 정답 ID 비교"]
    K --> L["Model · 선택 ID 및 채점 결과"]
    L --> M["SessionAttributes · 두 퀴즈 상태 유지"]
    M --> G
```

## 프로젝트 구조

```mermaid
flowchart TD
    root["저장소 루트"] --> readme["README.md"]
    root --> config["Gradle 설정과 실행 스크립트"]
    root --> wrapper["gradle/wrapper"]
    root --> src["src"]
    src --> main["main"]
    src --> test["test"]
    main --> generation["generation · 응답 파싱과 검증"]
    main --> quiz["quiz · 퀴즈 모델"]
    main --> study["study · 웹 요청 처리"]
    main --> resources["resources · 실행용 샘플과 HTML"]
    test --> tests["GenerationServiceTest.java"]
    test --> fixture["sample-generation.json"]
```

아래 경로는 `build.gradle`이 있는 저장소 루트 기준입니다.

| 경로                                     | 파일 및 역할                                                                                                                                                                                                                                                                                         |
| ---------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 루트                            | `README.md` · 프로젝트 안내<br>`build.gradle` · 빌드와 의존성 설정<br>`settings.gradle` · Gradle 프로젝트 이름<br>`gradlew`, `gradlew.bat` · Gradle 실행 스크립트<br>`.gitattributes`, `.gitignore` · Git 설정                                                                                       |
| `gradle/wrapper/`                        | `gradle-wrapper.jar`, `gradle-wrapper.properties` · Wrapper 실행 및 Gradle 버전 설정                                                                                                                                                                                                                 |
| `src/main/java/com/devstudy/`            | `DevstudyAlldayApplication.java` · Spring Boot 실행 클래스                                                                                                                                                                                                                                           |
| `src/main/java/com/devstudy/generation/` | `GenerationResult.java` · 하루치 생성 응답 모델<br>`GenerationService.java` · 샘플 JSON 로딩, 파싱 및 응답 전체 검증<br>`GenerationValidator.java` · 학습 항목, 개발 용어, 개념키, 퀴즈 검증<br>`TopicSelector.java` · DB 게시 이력 기반 주제 선정 예정<br>`DailyScheduler.java` · 정해진 시각에 실행 예정 |
| `src/main/java/com/devstudy/quiz/`       | `Quiz.java` · 퀴즈 모델<br>`QuizOption.java` · 선지 모델                                                                                                                                                                                                                                             |
| `src/main/java/com/devstudy/study/` | `StudyController.java` · 학습 화면 조회, 개발·개인 학습 채점, 세션 상태 유지 |
| `src/main/resources/` | `application.yaml` · Spring Boot 설정<br>`samples/sample-generation.json` · 실행용 학습 자료 샘플<br>`templates/study.html` · 학습 자료, 퀴즈, 채점 결과 및 선지별 해설 표시 |
| `src/test/java/com/devstudy/generation/` | `GenerationServiceTest.java` · 정상 JSON 처리, 필수 항목과 개념키 형식, 선지와 정답 ID 검증 테스트                                                                                                                                                                                                   |
| `src/test/resources/`                    | `sample-generation.json` · 하루치 생성 응답 샘플                                                                                                                                                                                                                                                     |

## 웹 실행

저장소 루트의 PowerShell에서 서버를 실행한 뒤 [http://localhost:8080/study](http://localhost:8080/study)에 접속합니다.

```powershell
.\gradlew.bat bootRun
```

서버를 종료하려면 `Ctrl + C`를 누릅니다.

## 테스트 실행

저장소 루트의 PowerShell에서 실행합니다.

```powershell
.\gradlew.bat test --tests "com.devstudy.generation.GenerationServiceTest"
```

`GenerationServiceTest`에는 정상 응답 1개와 잘못된 입력 13개를 다루는 JUnit 테스트가 있습니다. 2026-12-21 실행 결과 14개 모두 통과했습니다.
