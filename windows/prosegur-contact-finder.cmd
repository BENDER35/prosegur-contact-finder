@echo off
rem Lanzador Windows para Prosegur Contact Finder (delega en el .ps1 de esta carpeta)
setlocal
powershell -ExecutionPolicy Bypass -File "%~dp0prosegur-contact-finder.ps1" %*
exit /b %ERRORLEVEL%
