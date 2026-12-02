# 개발자 데일리 학습 프로그램

개발 기술과 개인 학습 주제를 매일 공부할 수 있도록 하루치 학습 자료를 만드는 Spring Boot 프로젝트입니다. 하루치 자료에는 **개발 주제와 퀴즈, 개인 학습 주제와 퀴즈, 개발 용어 설명**이 각각 하나씩 들어갑니다. 각 퀴즈에는 질문, 선지 4개, 정답 선지 ID, 선지별 해설을 담도록 설계했습니다.

## 개발 현황 · 2026-12-02

| 구분           | 구현 내용                                                                                                                                                                                                                                                 |
| -------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 설정  | Java 21, Spring Boot 4.2.0, Gradle Wrapper 9.9.2, Spring MVC로 초기화했습니다.                                                                                                                                                                            |
| 생성 응답 모델 | `GenerationResult`는 두 학습 주제와 개발 용어를, `Quiz`와 `QuizOption`은 문제와 선지를 담습니다.                                                                                                                                                          |
| JSON 파싱      | `GenerationService.parseAndValidate()`는 JSON 문자열을 Jackson으로 `GenerationResult`로 변환하고, 개발 퀴즈와 개인 학습 퀴즈를 차례로 검증합니다. 두 퀴즈가 통과하면 결과를 반환합니다.                                                                   |
| 퀴즈 검증      | `GenerationValidator.validateQuiz()`는 퀴즈와 질문의 필수값, 선지 4개, 정답 ID를 확인합니다. 각 선지의 ID 범위와 중복, 문구와 해설의 필수값, 문구 중복, 정답 ID가 가리키는 선지의 존재 여부를 검사합니다. 실패하면 `IllegalArgumentException`을 던집니다. |
| 테스트         | 정상 JSON 처리, `null` 퀴즈, 공백 질문, 선지 3개, 정답 ID 누락을 JUnit으로 확인했습니다. `loadSampleResult()`로 여러 테스트에서 사용하는 샘플 로딩과 파싱을 공통화했습니다.                                                                               |

다음 작업은 새로 추가한 선지 검증을 JUnit 테스트로 남기고, 학습 자료 전체의 필수값과 개념키 형식, 요청한 주제와의 일치 여부를 검증하는 것입니다. 생성 API 연동, DB 이력을 통한 주제 선정, 예약 실행은 후속 작업입니다.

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

| 경로                                     | 파일 및 역할                                                                                                                                                                                                                                                                       |
| ---------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 프로젝트 루트                            | `README.md` · 프로젝트 안내<br>`build.gradle` · 빌드와 의존성 설정<br>`settings.gradle` · Gradle 프로젝트 이름<br>`gradlew`, `gradlew.bat` · Gradle 실행 스크립트<br>`.gitattributes`, `.gitignore` · Git 설정                                                                     |
| `gradle/wrapper/`                        | `gradle-wrapper.jar`, `gradle-wrapper.properties` · Wrapper 실행 및 Gradle 버전 설정                                                                                                                                                                                               |
| `src/main/java/com/devstudy/`            | `DevstudyAlldayApplication.java` · Spring Boot 실행 클래스                                                                                                                                                                                                                         |
| `src/main/java/com/devstudy/generation/` | `GenerationResult.java` · 하루치 생성 응답 모델<br>`GenerationService.java` · JSON 파싱 및 퀴즈 검증 연결<br>`GenerationValidator.java` · 퀴즈 구조와 선지·정답 검증<br>`TopicSelector.java` · DB 게시 이력 기반 주제 선정 예정<br>`DailyScheduler.java` · 정해진 시각에 실행 예정 |
| `src/main/java/com/devstudy/quiz/`       | `Quiz.java` · 퀴즈 모델<br>`QuizOption.java` · 선지 모델                                                                                                                                                                                                                           |
| `src/main/java/com/devstudy/study/`      | 학습 기능용 패키지 폴더                                                                                                                                                                                                                                                            |
| `src/main/resources/`                    | `application.yaml` · Spring Boot 설정<br>`static/`, `templates/` · 웹 리소스용 폴더                                                                                                                                                                                                |
| `src/test/java/com/devstudy/generation/` | `GenerationServiceTest.java` · 정상 JSON 처리와 퀴즈 필수값·선지 개수 검증 테스트                                                                                                                                                                                                  |
| `src/test/resources/`                    | `sample-generation.json` · 하루치 생성 응답 샘플                                                                                                                                                                                                                                   |

## 테스트 실행

저장소 루트의 PowerShell에서 실행합니다.

```powershell
.\gradlew.bat test --tests "com.devstudy.generation.GenerationServiceTest"
```

2026-12-02 Gradle 실행에서 JUnit 테스트 5개가 통과했습니다. 이후 추가한 선지 검증은 별도 실행으로 정상 입력 1건과 오류 입력 8건을 확인했습니다.
