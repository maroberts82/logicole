@setlocal enableextensions enabledelayedexpansion
@ECHO off

set tgtDatabase=inventory

echo.
echo =============================================================================================
echo Data export script for %tgtDbPath% initiated %date% %time% by %username%
echo.

echo.
echo First, Get collection names for database %tgtDatabase%, write them to a text file
echo.
mongo --eval "db = db.getSiblingDB('%tgtDatabase%'); db.getCollectionNames().forEach( function(doc) { print(doc) });" > collectionNames_%tgtDatabase%.txt

echo.
echo Next, read collectionnames from text file and run monogexport
echo.
set /a count = 0
for /F "tokens=*" %%A in (collectionNames_%tgtDatabase%.txt) do ( 
  set x=%%A
  set x7=!x:~0,7!
  set x13=!x:~0,13!
  if "!x7!" == "MongoDB" (
      echo Header Line "MongoDB"
  ) else if "!x13!" == "connecting to" (
      echo Header Line "connecting to"
  ) else (
     echo.
     echo mongoexport --db !tgtDatabase! -c !x! --sort '{_id: 1}' --out !tgtDatabase!\!x!.json
     mongoexport --db !tgtDatabase! --collection !x! --sort "{_id: 1}" --out !tgtDatabase!\!x!.json
     echo.
  )
)

echo.
echo Finally, remove text file
echo.
echo del collectionNames_%tgtDatabase%.txt
del collectionNames_%tgtDatabase%.txt

echo.
echo.
echo If you see output .JSON files looking different from your Git Repo, run the following command from GitBash: 
echo   unix2dos *.json
echo.
echo. 
echo Have a nice day!
echo.


