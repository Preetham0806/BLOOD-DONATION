FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY . .
RUN mkdir -p out && javac --add-modules jdk.httpserver -encoding UTF-8 -d out src/*.java
CMD ["java", "--add-modules", "jdk.httpserver", "-cp", "out", "Main"]