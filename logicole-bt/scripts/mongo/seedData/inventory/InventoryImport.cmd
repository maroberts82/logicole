@setlocal enableextensions enabledelayedexpansion
@ECHO off

set tgtDbPath=inventory

echo.
echo =============================================================================================
echo Data import script for %tgtDbPath% initiated %date% %time% by %username%
echo.

echo.
echo Read JSON files from %tgtDbPath% directory and monogimport into corresponding collections...
echo.

for /r %%f in ("%tgtDbPath%\*.json") do (
  echo mongoimport --db %tgtDbPath% -c %%~nf --file %%f --drop
  mongoimport --db %tgtDbPath% -c %%~nf --file %%f --drop
  echo.
)

echo.
echo.
echo Have a nice Day!
echo.
