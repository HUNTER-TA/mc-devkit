FROM eclipse-temurin:21-jdk-jammy

LABEL org.opencontainers.image.description="Unified Minecraft Plugin Builder (JDK 21 + Gradle 8.12.1)"

ENV GRADLE_VERSION=8.12.1
ENV PATH=/opt/gradle/gradle-${GRADLE_VERSION}/bin:${PATH}

RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    unzip \
    git \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Install Gradle (used to bootstrap/refresh gradle wrapper and run builds)
RUN mkdir -p /opt/gradle \
    && curl -fsSL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o /tmp/gradle.zip \
    && unzip -q /tmp/gradle.zip -d /opt/gradle \
    && rm /tmp/gradle.zip

WORKDIR /workspace
