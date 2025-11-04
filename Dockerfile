FROM tomcat:10.1-jdk21-temurin

# Видалити дефолтні додатки Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Копіювати WAR файл
COPY app/build/libs/app.war /usr/local/tomcat/webapps/ROOT.war

# Відкрити порт
EXPOSE 8080

# Запустити Tomcat
CMD ["catalina.sh", "run"]
