@echo off
chcp 65001 >nul
cd /d %~dp0

rem 本机 JDK8 的位置，换机器的话改这里，或者自己先配好 JAVA_HOME
if "%JAVA_HOME%"=="" set JAVA_HOME=C:\Users\Yyyxv\.jdks\corretto-1.8.0_492

echo ============================================
echo   迹忆后端 - h2 内存演示模式
echo   重启后数据会清空，别当正式环境用
echo ============================================
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
pause
