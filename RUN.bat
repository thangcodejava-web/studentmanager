@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -Command "$env:SPRING_PROFILES_ACTIVE='sqlserver'; $env:DB_PASSWORD=[System.Net.NetworkCredential]::new('',(Read-Host 'Nhap mat khau SQL Server' -AsSecureString)).Password; & '.\mvnw.cmd' clean spring-boot:run; exit $LASTEXITCODE"
pause
