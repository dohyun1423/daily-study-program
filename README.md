# 개발자 데일리 학습 프로그램

개발 기술과 개인 학습 주제를 매일 공부할 수 있도록 하루치 학습 자료를 만드는 Spring Boot 프로젝트입니다. 하루치 자료에는 **개발 주제와 퀴즈, 개인 학습 주제와 퀴즈, 개발 용어 설명**이 각각 하나씩 들어갑니다. 각 퀴즈에는 질문, 선지 4개, 정답 선지 ID, 선지별 해설을 담도록 설계했습니다.

## 개발 현황 · 2026-12-10

| 구분           | 구현 내용                                                                                                                                                                                                                                                                                                                                 |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 설정  | Java 21, Spring Boot 4.2.0, Gradle Wrapper 9.9.2, Spring MVC로 초기화했습니다.                                                                                                                                                                                                                                                            |
| 생성 응답 모델 | `GenerationResult`는 두 학습 주제와 개발 용어를, `Quiz`와 `QuizOption`은 문제와 선지를 담습니다.                                                                                                                                                                                                                                          |
| JSON 파싱      | `GenerationService.parseAndValidate()`는 Jackson으로 JSON을 `GenerationResult`로 변환한 뒤 `validateResult()`로 응답 전체를 검증합니다.                                                                                                                                                                                                   |
| 학습 자료 검증 | `GenerationValidator.validateResult()`는 개발 학습, 개인 학습, 개발 용어가 모두 있는지 확인합니다. 학습 항목의 주제·설명·개념키와 개발 용어의 이름·설명·개념키를 검사합니다. 개념키는 `http.idempotency`, `db.connection-pool`처럼 소문자 영문과 숫자로 구성된 두 부분을 점으로 연결하며, 각 부분의 단어는 하이픈으로 연결할 수 있습니다. |
| 퀴즈 검증      | `GenerationValidator.validateQuiz()`는 질문, 선지 4개, 정답 ID를 확인합니다. 선지 ID는 1부터 4까지 한 번씩 나타나야 하며, 문구와 해설은 필수입니다. 앞뒤 공백을 제거한 선지 문구의 중복과 정답 ID가 같은 퀴즈의 선지를 가리키는지도 검사합니다. 검증 실패 시 `IllegalArgumentException`을 던집니다.                                       |
| 테스트         | 기존 정상 JSON과 필수값 검증에 5개 사례를 추가했습니다. 공백 학습 주제, 잘못된 개발 용어 개념키, 중복 선지 ID, 존재하지 않는 정답 선지 ID, JSON의 개발 용어 누락을 다룹니다.                                                                                                                                                              |

후속 작업은 요청한 개념키와 응답의 개념키 일치 여부 검증, 생성 API 연동, DB 이력을 통한 주제 선정, 예약 실행입니다.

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
    test --> tests["GenerationServiceTest.java"]
    test --> fixture["sample-generation.json"]
```

아래 경로는 `build.gradle`이 있는 저장소 루트 기준입니다.

| 경로                                     | 파일 및 역할                                                                                                                                                                                                                                                                                         |
| ---------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 루트                            | `README.md` · 프로젝트 안내<br>`build.gradle` · 빌드와 의존성 설정<br>`settings.gradle` · Gradle 프로젝트 이름<br>`gradlew`, `gradlew.bat` · Gradle 실행 스크립트<br>`.gitattributes`, `.gitignore` · Git 설정                                                                                       |
| `gradle/wrapper/`                        | `gradle-wrapper.jar`, `gradle-wrapper.properties` · Wrapper 실행 및 Gradle 버전 설정                                                                                                                                                                                                                 |
| `src/main/java/com/devstudy/`            | `DevstudyAlldayApplication.java` · Spring Boot 실행 클래스                                                                                                                                                                                                                                           |
| `src/main/java/com/devstudy/generation/` | `GenerationResult.java` · 하루치 생성 응답 모델<br>`GenerationService.java` · JSON 파싱 및 응답 전체 검증 연결<br>`GenerationValidator.java` · 학습 항목, 개발 용어, 개념키, 퀴즈 검증<br>`TopicSelector.java` · DB 게시 이력 기반 주제 선정 예정<br>`DailyScheduler.java` · 정해진 시각에 실행 예정 |
| `src/main/java/com/devstudy/quiz/`       | `Quiz.java` · 퀴즈 모델<br>`QuizOption.java` · 선지 모델                                                                                                                                                                                                                                             |
| `src/main/java/com/devstudy/study/`      | 학습 기능용 패키지 폴더                                                                                                                                                                                                                                                                              |
| `src/main/resources/`                    | `application.yaml` · Spring Boot 설정<br>`static/`, `templates/` · 웹 리소스용 폴더                                                                                                                                                                                                                  |
| `src/test/java/com/devstudy/generation/` | `GenerationServiceTest.java` · 정상 JSON 처리, 필수 항목과 개념키 형식, 선지와 정답 ID 검증 테스트                                                                                                                                                                                                   |
| `src/test/resources/`                    | `sample-generation.json` · 하루치 생성 응답 샘플                                                                                                                                                                                                                                                     |

## 테스트 실행

저장소 루트의 PowerShell에서 실행합니다.

```powershell
.\gradlew.bat test --tests "com.devstudy.generation.GenerationServiceTest"
```

`GenerationServiceTest`에는 정상 응답 1개와 잘못된 입력 13개를 다루는 JUnit 테스트가 있습니다.
