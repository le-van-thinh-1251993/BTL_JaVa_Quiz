@echo off
cd /d "%~dp0"
echo 🛠 Compiling all Java files...

for /r src %%f in (*.java) do (
    echo Compiling %%f
    javac -d bin -cp "lib/sqlite-jdbc-3.45.1.0.jar" "%%f"
)

echo ✅ Done compiling!
pause
