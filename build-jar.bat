@echo off
setlocal
where java >nul 2>&1 || (
  echo Error: JDK 21 is required on PATH.
  exit /b 1
)
if exist gradlew.bat (
  call gradlew.bat build
) else (
  where gradle >nul 2>&1 || (
    echo Error: Install Gradle 8.10+ and re-run.
    exit /b 1
  )
  call gradle build
)
if errorlevel 1 exit /b 1
echo Done. Compiled JARs are in buildlibsdir buildlibs*.jar
