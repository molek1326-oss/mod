@echo off
cd /d "%~dp0"
if not exist gradle-9.2.1 (
  echo Pobieram Gradle...
  powershell -NoProfile -Command "Invoke-WebRequest https://services.gradle.org/distributions/gradle-9.2.1-bin.zip -OutFile g.zip; Expand-Archive g.zip ."
)
call gradle-9.2.1\bin\gradle.bat build
echo.
echo Jesli BUILD SUCCESSFUL, mod jest w folderze build\libs
pause
