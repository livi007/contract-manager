@echo off
echo Starting ACOMS Backend (dev profile, H2 in-memory, port 8081)...
set JAVA_HOME=C:\Program Files\Java\jdk-17
set MVN=c:\Users\wwwli\OneDrive\Desktop\AI Contract Oblication\tools\apache-maven-3.9.6\bin\mvn.cmd
"%MVN%" spring-boot:run -Dspring-boot.run.profiles=dev
