@echo off
title OctaDevs TOURNAMENTS - Minecraft Server
color 0B

echo.
echo  ============================================
echo       OctaDevs TOURNAMENTS - Server
echo       Paper 1.21.1 Build 133
echo  ============================================
echo.
echo  [*] Starting server...
echo.

:: Use the correct Java 21 path
set JAVA_PATH="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot\bin\java.exe"

:: Check if Java exists
if not exist %JAVA_PATH% (
    echo  [!] Java 21 not found at expected path!
    echo  [!] Trying system Java...
    set JAVA_PATH=java
)

%JAVA_PATH% -Xms2G -Xmx4G -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M -XX:G1ReservePercent=20 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem -XX:MaxTenuringThreshold=1 -Dusing.aikars.flags=https://mcflags.emc.gs -Daikars.new.flags=true -jar paper-1.21.1-133.jar --nogui

echo.
echo  [*] Server stopped.
echo  [*] Press any key to restart or close window to stop.
pause
