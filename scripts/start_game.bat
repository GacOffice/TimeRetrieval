@echo off
setlocal
set WORLD_DIR=world
set FLAG_FILE=..\shared\regenerate_world.flag
set SERVER_CMD=java -Xmx4G -jar neoforge-server.jar --nogui

:loop
if exist "%FLAG_FILE%" (
    echo [TimeRetrieval] Found %FLAG_FILE% - deleting '%WORLD_DIR%' for full regeneration...
    if exist "%WORLD_DIR%" rmdir /s /q "%WORLD_DIR%"
    del /f /q "%FLAG_FILE%"
)

echo [TimeRetrieval] Starting GAME server...
%SERVER_CMD%

if exist "%FLAG_FILE%" (
    echo [TimeRetrieval] Restart requested via %FLAG_FILE%. Looping...
    timeout /t 2 /nobreak >nul
    goto loop
)

echo [TimeRetrieval] Server stopped normally.
endlocal
