@echo off
REM Run this lab on Windows:  run.cmd
REM
REM THE TESTS ARE SUPPOSED TO FAIL. Two of the three report a customer charged three times.
REM Nothing is misconfigured; that is the exercise.

echo ================================================================
echo  1. The requirement, as a test - this FAILS on a fresh clone
echo ================================================================
call mvnw.cmd -q -B test
set TEST_RESULT=%ERRORLEVEL%

echo.
echo ================================================================
echo  2. The same failure, live
echo ================================================================
call mvnw.cmd -q -B spring-boot:run

echo.
if %TEST_RESULT%==0 (
  echo Tests passed - you have fixed it. Check the run above charged once.
) else (
  echo Tests failed, as expected on a fresh clone. Now read README.md.
)
