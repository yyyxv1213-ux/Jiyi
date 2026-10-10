@echo off
chcp 65001 >nul
cd /d %~dp0

if "%JAVA_HOME%"=="" set JAVA_HOME=C:\Users\Yyyxv\.jdks\corretto-1.8.0_492

echo 连接本机 mysql 启动，记得先建好 jiyi 库
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
pause
