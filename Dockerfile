# Imagem da aplicacao BiblioTech
# O .jar NAO e compilado aqui: ele vem pronto e testado da etapa de commit do CircleCI
# (workspace/app.jar) - "construa uma vez, implante muitas".
FROM eclipse-temurin:21-jre

WORKDIR /app
RUN useradd --system --uid 1001 appuser
COPY workspace/app.jar app.jar
USER appuser

# Limita a memoria da JVM ao container (plano gratuito do Render tem 512 MB)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080

# O Render informa a porta pela variavel PORT; localmente o padrao e 8080
ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8080}"]
