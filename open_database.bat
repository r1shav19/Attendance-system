@echo off
echo Opening SQLite Database...
echo.
echo Database Location: %cd%\attendance_system.db
echo.
echo If DB Browser for SQLite is installed, it should open automatically.
echo Otherwise, manually open DB Browser for SQLite and navigate to:
echo %cd%\attendance_system.db
echo.
pause

REM Try to open with DB Browser for SQLite if it's in PATH
start "" "attendance_system.db" 2>nul

REM If that doesn't work, show instructions
if errorlevel 1 (
    echo.
    echo DB Browser for SQLite not found in PATH.
    echo Please:
    echo 1. Download DB Browser for SQLite from https://sqlitebrowser.org/dl/
    echo 2. Install it
    echo 3. Open the application manually
    echo 4. Open the database file: %cd%\attendance_system.db
)
