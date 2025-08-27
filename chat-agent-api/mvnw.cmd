\
@ECHO OFF
SETLOCAL
SET MVNW_DIR=%~dp0
SET WRAPPER_JAR=%MVNW_DIR%\.mvn\wrapper\maven-wrapper.jar
SET WRAPPER_PROPERTIES=%MVNW_DIR%\.mvn\wrapper\maven-wrapper.properties
IF NOT EXIST "%WRAPPER_JAR%" (
  ECHO Downloading Maven Wrapper jar...
  IF NOT EXIST "%MVNW_DIR%\.mvn\wrapper" mkdir "%MVNW_DIR%\.mvn\wrapper"
  powershell -Command "Invoke-WebRequest -UseBasicParsing https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar -OutFile '%WRAPPER_JAR%'"
)
java -classpath "%WRAPPER_JAR%" -Dmaven.multiModuleProjectDirectory="%MVNW_DIR%" org.apache.maven.wrapper.MavenWrapperMain %*
