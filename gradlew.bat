@echo off
setlocal
set V=8.13
set D=%USERPROFILE%\.gradle\manual-wrapper\gradle-%V%
set BIN=%D%\gradle-%V%\bin\gradle.bat
set ZIP=%D%\gradle-%V%-bin.zip
if not exist "%BIN%" (
  if not exist "%D%" mkdir "%D%"
  if not exist "%ZIP%" powershell -NoProfile -Command "Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%V%-bin.zip' -OutFile '%ZIP%'"
  if errorlevel 1 exit /b 1
  powershell -NoProfile -Command "Expand-Archive -Path '%ZIP%' -DestinationPath '%D%' -Force"
  if errorlevel 1 exit /b 1
)
call "%BIN%" %*
exit /b %ERRORLEVEL%
