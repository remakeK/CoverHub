FROM gradle:8.14-jdk17 AS builder

WORKDIR /app

COPY . .

RUN --mount=type=cache,target=/root/.gradle \
	gradle clean bootJar --no-daemon

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar
COPY --from=builder /app/scripts/convert-video-to-hls.sh /app/scripts/convert-video-to-hls.sh
COPY --from=builder /app/scripts/convert-audio-to-hls.sh /app/scripts/convert-audio-to-hls.sh
COPY --from=builder /app/scripts/convert-image-to-thumbnail.sh /app/scripts/convert-image-to-thumbnail.sh
COPY --from=builder /app/scripts/convert-image-to-avatar.sh /app/scripts/convert-image-to-avatar.sh

RUN apt-get update \
    && apt-get install -y --no-install-recommends ffmpeg \
    && sed -i 's/\r$//' /app/scripts/*.sh \
    && chmod +x /app/scripts/convert-video-to-hls.sh \
    && chmod +x /app/scripts/convert-audio-to-hls.sh \
    && chmod +x /app/scripts/convert-image-to-thumbnail.sh \
    && chmod +x /app/scripts/convert-image-to-avatar.sh \
    && rm -rf /var/lib/apt/lists/*

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
