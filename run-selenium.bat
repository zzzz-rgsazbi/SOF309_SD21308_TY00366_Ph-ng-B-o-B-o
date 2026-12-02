@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if not exist "%JAVA_HOME%\bin\java.exe" (
    set "JAVA_HOME="
    for /d %%J in ("C:\Program Files\Java\jdk*" "C:\Program Files\Eclipse Adoptium\jdk*" "%USERPROFILE%\.jdks\*") do (
        if exist "%%~J\bin\java.exe" set "JAVA_HOME=%%~J"
    )
    if "!JAVA_HOME!"=="" (
        for /d %%D in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do (
            if exist "%%~D\jbr\bin\java.exe" set "JAVA_HOME=%%~D\jbr"
        )
    )
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERROR] Khong tim thay JDK hoac JAVA_HOME hop le.
    exit /b 1
)

set "MVN_CMD="
where mvn >nul 2>nul
if %errorlevel%==0 (
    set "MVN_CMD=mvn"
)

if "%MVN_CMD%"=="" (
    for /d %%D in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do (
        if exist "%%~D\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" (
            set "MVN_CMD=%%~D\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
        ) else if exist "%%~D\plugins\maven\lib\maven3\bin\mvn.cmd" (
            set "MVN_CMD=%%~D\plugins\maven\lib\maven3\bin\mvn.cmd"
        )
    )
)

if "%MVN_CMD%"=="" (
    echo [ERROR] Khong tim thay Maven tren may.
    echo Vui long cai Maven hoac mo du an bang IntelliJ IDEA de chay testng.xml.
    exit /b 1
)

echo [INFO] JAVA_HOME: %JAVA_HOME%
echo [INFO] Maven: %MVN_CMD%
echo [INFO] Dang chay Selenium TestNG Suite...
call "%MVN_CMD%" test -Ptestng %*
set "EXIT_CODE=%errorlevel%"

echo.
if %EXIT_CODE%==0 (
    echo [SUCCESS] Toan bo kich ban Selenium da PASS!
) else (
    echo [FAILED] Co kich ban Selenium bi FAIL. Kiem tra thu muc screenshots va target\surefire-reports.
)
exit /b %EXIT_CODE%
