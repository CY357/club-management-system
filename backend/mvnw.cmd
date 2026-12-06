@echo off
REM ============================================================
REM  Maven Wrapper（脚本式，无需 maven-wrapper.jar）
REM  用途：在未安装 Maven 的机器上自动下载并使用 Maven 3.9.9
REM  用法：mvnw.cmd clean package
REM        mvnw.cmd spring-boot:run
REM ============================================================
setlocal enabledelayedexpansion

set "BASE_DIR=%~dp0"
set "BASE_DIR=%BASE_DIR:~0,-1%"
set "MVN_VERSION=3.9.9"
set "DIST_DIR=%BASE_DIR%\.mvn\wrapper\dists"
set "MVN_HOME=%DIST_DIR%\apache-maven-%MVN_VERSION%"
set "MVN_BIN=%MVN_HOME%\bin\mvn.cmd"

REM 1) 系统已安装 Maven 时直接使用，避免重复下载
where mvn >nul 2>nul
if %ERRORLEVEL%==0 (
    echo [mvnw] 检测到系统已安装 Maven，直接使用系统 Maven。
    call mvn %*
    exit /b %ERRORLEVEL%
)

REM 2) 本地缓存已存在时直接运行
if exist "%MVN_BIN%" goto run

REM 3) 首次使用：下载并解压 Maven 发行包（国内网络慢可换成阿里云镜像地址）
echo [mvnw] 未检测到 Maven，正在下载 Apache Maven %MVN_VERSION% ...
if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
set "ZIP_FILE=%DIST_DIR%\apache-maven-%MVN_VERSION%-bin.zip"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VERSION%/apache-maven-%MVN_VERSION%-bin.zip' -OutFile '%ZIP_FILE%'"
if not exist "%ZIP_FILE%" (
    echo [mvnw] Maven 下载失败，请检查网络后重试，或手动安装 Maven 并配置到 PATH。
    exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Path '%ZIP_FILE%' -DestinationPath '%DIST_DIR%' -Force"
del "%ZIP_FILE%" >nul 2>nul
echo [mvnw] Maven 下载完成。

:run
if not exist "%MVN_BIN%" (
    echo [mvnw] 未找到 Maven 可执行文件：%MVN_BIN%
    exit /b 1
)
call "%MVN_BIN%" %*
exit /b %ERRORLEVEL%
