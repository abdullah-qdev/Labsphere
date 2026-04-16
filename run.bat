@echo off
echo Starting LabSphere - Laboratory Test Results Portal...

REM Load user and machine PATH paths to ensure java is found even if just installed
REM This addresses the issue where the terminal hasn't refreshed its PATH yet
setlocal enabledelayedexpansion
for /f "tokens=2,*" %%A in ('reg query "HKLM\System\CurrentControlSet\Control\Session Manager\Environment" /v Path') do set MachinePath=%%B
for /f "tokens=2,*" %%A in ('reg query "HKCU\Environment" /v Path 2^>nul') do set UserPath=%%B
set PATH=%MachinePath%;%UserPath%;%PATH%

REM Compile the project
echo Compiling...
javac -cp "d:\Labsphere\lib\*" -d target\classes -sourcepath src\main\java src\main\java\labsphere\Main.java src\main\java\labsphere\ui\*.java src\main\java\labsphere\ui\panels\*.java src\main\java\labsphere\ui\components\*.java src\main\java\labsphere\dao\*.java src\main\java\labsphere\service\*.java src\main\java\labsphere\util\*.java src\main\java\labsphere\model\*.java src\main\java\labsphere\ui\theme\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

REM Run the application
echo Application starting...
java -cp "target\classes;d:\Labsphere\lib\*" labsphere.Main

endlocal
