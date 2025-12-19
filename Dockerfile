FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY src/ ./src/

RUN mkdir -p out && \
    cd src && \
    javac -d ../out Main.java model/*.java algorithm/*.java ui/*.java

WORKDIR /app/out

ENV DISPLAY=:0

CMD ["java", "Main"]
