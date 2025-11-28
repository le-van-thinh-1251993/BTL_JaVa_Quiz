@echo off
cd /d "%~dp0"
echo 🛠 Building project...
for /r src %%f in (*.java) do javac -d bin -cp "lib/sqlite-jdbc-3.45.1.0.jar" "%%f"
jar cfm QuizApp.jar manifest.txt -C bin .
echo ✅ Build complete!
pause
