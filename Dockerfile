    # ==========================================
    # [STEP 6-4-3 | 추가]
    # 1단계: Spring Boot 애플리케이션 빌드
    # ==========================================

    # FROM:
    # 이미 만들어진 Docker Image를 기반으로 사용
    # Java 21 JDK가 설치된 Linux 환경
    #
    # AS build:
    # 첫 번째 빌드 단계에 build라는 이름 부여
    FROM eclipse-temurin:21-jdk-jammy AS build

    # WORKDIR:
    # 컨테이너 내부의 작업 디렉터리 지정
    WORKDIR /workspace

    # COPY:
    # 내 프로젝트의 파일을 이미지 내부로 복사
    COPY gradlew .
    COPY gradle/ gradle/
    COPY build.gradle settings.gradle ./

    # Windows 줄바꿈(CRLF)을 Linux 줄바꿈(LF)으로 변환
    # chmod +x: gradlew에 실행 권한 부여
    RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

    # Java 소스 코드 및 리소스 복사
    COPY src/main/ src/main/

    # RUN:
    # Docker Image를 생성하는 과정에서 명령어 실행
    #
    # bootJar:
    # 실행 가능한 Spring Boot JAR 파일 생성
    #
    # --no-daemon:
    # Gradle의 백그라운드 프로세스 유지 비활성화
    RUN ./gradlew --no-daemon bootJar

    # 생성된 실행용 JAR 파일을 app.jar라는 이름으로 복사
    # 일반 라이브러리용 plain.jar는 제외
    RUN jar_file="$(find build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar')" \
        && test -n "$jar_file" \
        && cp "$jar_file" /app.jar


    # ==========================================
    # 2단계: 실제 애플리케이션 실행 환경
    # ==========================================

    # 빌드가 끝났으므로 JDK 대신 JRE 사용
    FROM eclipse-temurin:21-jre-jammy

    WORKDIR /app

    # 보안:
    # root 대신 일반 사용자로 Spring Boot 실행
    RUN groupadd --system app \
        && useradd --system --gid app --no-create-home app

    # 첫 번째 빌드 단계에서 완성된 JAR 파일만 가져옴
    COPY --from=build /app.jar /app/app.jar

    # 이후 애플리케이션은 app 사용자 권한으로 실행
    USER app

    # EXPOSE:
    # 애플리케이션이 사용하는 컨테이너 내부 포트 안내
    EXPOSE 8080

    # ENTRYPOINT:
    # 컨테이너가 시작될 때 실행할 명령어
    ENTRYPOINT ["java", "-jar", "/app/app.jar"]