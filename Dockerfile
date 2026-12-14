
FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY lib/ ./lib/
COPY src/ ./src/
COPY web/ ./web/
COPY data/ ./data/

RUN mkdir -p out work && javac -cp "lib/*" -d out src/exam/*.java

EXPOSE 10000

CMD ["sh", "-c", "java -Dport=${PORT:-10000} -cp 'out:lib/*' exam.App"]
