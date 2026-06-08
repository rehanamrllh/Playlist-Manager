@echo off
chcp 65001 > nul
title UMM Playlist Music Manager

if not exist "bin" mkdir bin

echo Mengompilasi...
javac -encoding UTF-8 -d bin ^
    src\com\playlist\model\Song.java ^
    src\com\playlist\model\Playlist.java ^
    src\com\playlist\cli\PlaylistCLI.java ^
    src\com\playlist\gui\PlaylistGUI.java ^
    src\com\playlist\Main.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Kompilasi gagal! Periksa error di atas.
    pause
    exit /b %errorlevel%
)

echo Kompilasi berhasil!
echo.
java -cp bin com.playlist.Main %1
pause
