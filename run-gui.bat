@echo off
setlocal
cd /d "%~dp0"

set "JAVAC_CMD=C:\Program Files\Java\jdk-25\bin\javac.exe"
set "JAVAW_CMD=C:\Program Files\Java\jdk-25\bin\javaw.exe"

if not exist "%JAVAC_CMD%" (
    if defined JAVA_HOME (
        set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
        set "JAVAW_CMD=%JAVA_HOME%\bin\javaw.exe"
    ) else (
        set "JAVAC_CMD=javac"
        set "JAVAW_CMD=javaw"
    )
)

if not exist bin mkdir bin

echo [INFO] Derleme kontrol ediliyor...
"%JAVAC_CMD%" -encoding UTF-8 -d bin src\main\java\com\javamarket\enums\*.java src\main\java\com\javamarket\exception\*.java src\main\java\com\javamarket\model\*.java src\main\java\com\javamarket\event\*.java src\main\java\com\javamarket\repository\*.java src\main\java\com\javamarket\service\*.java src\main\java\com\javamarket\controller\*.java src\main\java\com\javamarket\ui\gui\*.java src\main\java\com\javamarket\ui\console\*.java src\main\java\com\javamarket\Main.java

if %ERRORLEVEL% NEQ 0 (
    echo [HATA] Derleme basarisiz oldu!
    pause
    exit /b %ERRORLEVEL%
)

echo [OK] X-Market POS GUI baslatiliyor...
start "" "%JAVAW_CMD%" -cp bin com.javamarket.Main
