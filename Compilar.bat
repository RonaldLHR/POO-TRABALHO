@echo off
rem Recompila o projeto e gera o BarbeariaRetro.jar
cd /d "%~dp0"
set JDK=%USERPROFILE%\.jdks\openjdk-24.0.2\bin
if exist out rmdir /s /q out
mkdir out
"%JDK%\javac" --release 8 -encoding UTF-8 -Xlint:-options -sourcepath src -d out src\barbearia\Main.java || goto erro
echo Main-Class: barbearia.Main> out\MANIFEST.MF
"%JDK%\jar" cfm BarbeariaRetro.jar out\MANIFEST.MF -C out barbearia || goto erro
echo Pronto! BarbeariaRetro.jar gerado.
pause
exit /b 0
:erro
echo Falhou a compilacao.
pause
exit /b 1
