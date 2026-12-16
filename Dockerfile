FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

COPY src ./src
COPY lib ./lib

RUN mkdir -p output && \
    find src -name "*.java" > sources.txt && \
    javac -encoding UTF-8 -d output -cp "lib/sqlite-jdbc-3.50.3.0.jar:output" @sources.txt && \
    rm -f sources.txt

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/output ./output
COPY lib ./lib
COPY resources ./resources

ENV PORT=8080
ENV PARKPULSE_DB=/app/data/parking.db

RUN mkdir -p /app/data
EXPOSE 8080

CMD ["sh", "-c", "java --enable-native-access=ALL-UNNAMED -cp output:lib/sqlite-jdbc-3.50.3.0.jar WebServer ${PORT:-8080}"]
