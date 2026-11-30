@echo off
setlocal EnableDelayedExpansion
if exist out rmdir /s /q out
if not exist out mkdir out
if not exist docs mkdir docs
set "SOURCES="
for /r src %%F in (*.java) do set "SOURCES=!SOURCES! "%%F""
for /r test %%F in (*.java) do set "SOURCES=!SOURCES! "%%F""
javac -encoding UTF-8 -d out !SOURCES!
if errorlevel 1 goto compile_failed
>docs\ket-qua-kiem-thu.txt echo Test run %DATE% %TIME%
java -cp out vn.edu.dau.bxh.test.TestXepHang >>docs\ket-qua-kiem-thu.txt 2>&1
if errorlevel 1 goto failed
java -cp out vn.edu.dau.bxh.test.TestTcpVaLuuTru >>docs\ket-qua-kiem-thu.txt 2>&1
if errorlevel 1 goto failed
for /l %%N in (1,1,5) do (
  echo Concurrent run %%N>>docs\ket-qua-kiem-thu.txt
  java -cp out vn.edu.dau.bxh.test.TestDongThoi >>docs\ket-qua-kiem-thu.txt 2>&1
  if errorlevel 1 goto failed
)
echo RESULT: PASS>>docs\ket-qua-kiem-thu.txt
type docs\ket-qua-kiem-thu.txt
exit /b 0
:failed
echo RESULT: FAIL>>docs\ket-qua-kiem-thu.txt
type docs\ket-qua-kiem-thu.txt
exit /b 1
:compile_failed
>docs\ket-qua-kiem-thu.txt echo RESULT: FAIL - COMPILE FAILED
type docs\ket-qua-kiem-thu.txt
exit /b 1
