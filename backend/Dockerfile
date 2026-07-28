# syntax=docker/dockerfile:1

FROM maven:3.9.16-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml ./
COPY src/ src/

RUN --mount=type=cache,target=/root/.m2 \
    --mount=type=secret,id=corporate_ca,required=false \
    set -eu; \
    CACERTS="$JAVA_HOME/lib/security/cacerts"; \
    cp "$CACERTS" /tmp/cacerts.original; \
    restore_cacerts() { \
      cp /tmp/cacerts.original "$CACERTS"; \
      rm -f /tmp/cacerts.original; \
    }; \
    trap restore_cacerts EXIT; \
    if [ -s /run/secrets/corporate_ca ]; then \
      keytool \
        -importcert \
        -noprompt \
        -trustcacerts \
        -alias corporate-build-ca \
        -file /run/secrets/corporate_ca \
        -cacerts \
        -storepass changeit; \
    fi; \
    mvn \
      --batch-mode \
      clean \
      package \
      -DskipTests

FROM eclipse-temurin:17-jre-jammy AS runtime

WORKDIR /app

RUN apt-get update \
    && apt-get install \
        --yes \
        --no-install-recommends \
        curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system appgroup \
    && useradd \
        --system \
        --gid appgroup \
        --home-dir /app \
        --shell /usr/sbin/nologin \
        appuser

COPY --from=build \
    --chown=appuser:appgroup \
    /workspace/target/fraud-risk-engine-0.0.1-SNAPSHOT.jar \
    /app/app.jar

USER appuser

EXPOSE 8080

HEALTHCHECK \
    --interval=10s \
    --timeout=3s \
    --start-period=30s \
    --retries=5 \
    CMD curl \
        --fail \
        --silent \
        --show-error \
        http://localhost:8080/actuator/health \
        > /dev/null \
        || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
