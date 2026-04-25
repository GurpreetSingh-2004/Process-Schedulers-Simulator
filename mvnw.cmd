@echo off
setlocal
set WRAPPER_DIR=%~dp0.mvn\wrapper
set WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar
set WRAPPER_PROPERTIES=%WRAPPER_DIR%\maven-wrapper.properties
if not exist "%WRAPPER_JAR%" (
  echo Maven wrapper JAR not found at %WRAPPER_JAR%
  exit /b 1
)
java -Dmaven.multiModuleProjectDirectory=%~dp0 -Dmaven.wrapper.properties="%WRAPPER_PROPERTIES%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
