@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ============================================
echo   Java 八股文 - 打包工具
echo ============================================
echo.

:: ===== 配置 =====
set "JDK_HOME=C:\Program Files\Java\jdk-17"
set "APP_NAME=Java八股文"
set "APP_VERSION=1.0.0"
set "VENDOR=BaguaWen"
set "PROJECT_DIR=%~dp0"
set "TARGET_DIR=%PROJECT_DIR%target"
set "OUTPUT_DIR=%PROJECT_DIR%dist"
set "JP_INPUT=%TARGET_DIR%\jpackage-input"

:: ===== 检查 JDK =====
if not exist "%JDK_HOME%\bin\jpackage.exe" (
    echo [错误] 未找到 jpackage，请检查 JDK_HOME 配置
    echo 当前 JDK_HOME: %JDK_HOME%
    pause
    exit /b 1
)

:: 设置环境
set "JAVA_HOME=%JDK_HOME%"
set "PATH=%JDK_HOME%\bin;%PATH%"

:: ===== Step 1: Maven 编译打包 =====
echo [1/3] Maven 编译打包...
cd /d "%PROJECT_DIR%"
call mvn clean package -DskipTests
if errorlevel 1 (
    echo [错误] Maven 编译失败！
    pause
    exit /b 1
)
echo [1/3] 编译完成
echo.

:: ===== Step 2: 准备 JAR 目录 =====
echo [2/3] 准备打包目录...
if exist "%JP_INPUT%" rmdir /s /q "%JP_INPUT%"
mkdir "%JP_INPUT%"
copy "%TARGET_DIR%\baguawen-1.0.0.jar" "%JP_INPUT%\" >nul
copy "%TARGET_DIR%\lib\*.jar" "%JP_INPUT%\" >nul
echo [2/3] 准备完成
echo.

:: ===== Step 3: jpackage 打包 =====
echo [3/3] 使用 jpackage 生成应用...
if exist "%OUTPUT_DIR%\%APP_NAME%" rmdir /s /q "%OUTPUT_DIR%\%APP_NAME%"
if not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"

"%JDK_HOME%\bin\jpackage" ^
    --type app-image ^
    --name "%APP_NAME%" ^
    --app-version "%APP_VERSION%" ^
    --vendor "%VENDOR%" ^
    --dest "%OUTPUT_DIR%" ^
    --input "%JP_INPUT%" ^
    --main-jar baguawen-1.0.0.jar ^
    --add-modules javafx.controls,javafx.fxml,javafx.web,java.sql,jdk.crypto.cryptoki,jdk.crypto.ec ^
    --module-path "%JP_INPUT%" ^
    --java-options "-Dfile.encoding=UTF-8" ^
    --java-options "-Dsun.stdout.encoding=UTF-8" ^
    --java-options "-Dsun.stderr.encoding=UTF-8" ^
    --java-options "-Dhttps.protocols=TLSv1.2,TLSv1.3" ^
    --java-options "-Djdk.tls.client.protocols=TLSv1.2,TLSv1.3" ^
    --java-options "-Djava.net.preferIPv4Stack=true" ^
    --java-options "-XX:TieredStopAtLevel=1" ^
    --java-options "-XX:+UseSerialGC" ^
    --java-options "-Xms64m" ^
    --java-options "-Xmx256m" ^
    --java-options "--add-opens javafx.graphics/com.sun.javafx.scene=ALL-UNNAMED" ^
    --java-options "--add-opens javafx.fxml/com.sun.javafx.fxml=ALL-UNNAMED" ^
    --java-options "--add-opens javafx.web/com.sun.javafx.scene.web=ALL-UNNAMED" ^
    --java-options "--add-opens javafx.base/com.sun.javafx.binding=ALL-UNNAMED" ^
    --icon "%PROJECT_DIR%dist\app.ico"

if errorlevel 1 (
    echo [错误] jpackage 打包失败！
    pause
    exit /b 1
)

echo.
echo ============================================
echo   打包成功！
echo.
echo   应用位置: %OUTPUT_DIR%\%APP_NAME%\%APP_NAME%.exe
echo   大小:
for /f %%a in ('dir /s "%OUTPUT_DIR%\%APP_NAME%" 2^>nul ^| find "个文件"') do echo     %%a
echo.
echo   双击 %APP_NAME%.exe 即可运行（无需安装 Java）
echo   整个文件夹可以复制到任意电脑运行
echo ============================================
echo.
pause
