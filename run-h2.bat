@echo off
REM Runs showsgood with an in-memory database. No MySQL needed.
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
