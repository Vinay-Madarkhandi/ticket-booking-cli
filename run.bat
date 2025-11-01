@echo off
echo Building IRCTC Train Booking System...
call gradlew -p app installDist --console=plain
echo.
echo Starting application...
echo.
call app\build\install\app\bin\app.bat
