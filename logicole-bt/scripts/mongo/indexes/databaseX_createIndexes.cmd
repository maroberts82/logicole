@echo off

if "%1%" == "" (
   echo.
   echo ====================================================================================================================
   echo  Name: databaseX_createIndexes.cmd
   echo.
   echo  Summary: will call the appropriate 'create indexes' script for the applicable database
   echo.
   echo  Params:
   echo     1. the applicable database ^(e.g. asset, enterpriseCatalog, etc.^)
   echo.
   echo  Notes: 
   echo     1. Script can be called from logicole-bt\scripts\mongo\indexes OR logicole-bt\scripts\mongo\seedData\databaseName
   echo.
   echo     2. Script depends on proper naming convention and path of index scripts to be called:
   echo                               logicole-bt\scripts\mongo\indexes\createIndexes_databaseName.js
   echo.
   echo  Calling example:
   echo        databaseX_createIndexes.cmd asset
   echo ===================================================================================================================
   echo.
   echo Insufficient params entered...exiting....
   echo.
   exit /b
)

set database=%1
set indexScriptPath1=createIndexes_%database%.js
set indexScriptPath2=..\..\indexes\createIndexes_%database%.js
set indexScriptPath=
set indexScriptLogPath=
set dupeKeyErrors=

echo.
echo ===================================================================================================================
echo databaseX_createIndexes.cmd script STARTED %date% %time% by user %username% for database: %database%
echo.
echo.

if exist %indexScriptPath1% (
  set indexScriptPath=%indexScriptPath1%
) else if exist %indexScriptPath2% (
  set indexScriptPath=%indexScriptPath2%
) else (
  echo.
  echo Cannot find index script %indexScriptPath1% or %indexScriptPath2%...exiting...
  echo.
  exit /b
)
set indexScriptLogPath=%indexScriptPath%.log

echo Will run the following index-creation script in MongoDB: %indexScriptPath%
echo.
echo.
mongo < %indexScriptPath% > %indexScriptLogPath%
echo.
echo.

:: Look through log file for dupe key errors
for /F "delims=" %%a in ('findstr E11000 %indexScriptLogPath%') do (set dupeKeyErrors=%%a)

:: Echo out the logfile to the screen
for /F "tokens=* delims=" %%a in ('Type "%indexScriptLogPath%"') do (
         echo %%a   
)

echo.
echo databaseX_createIndexes.cmd script FINISHED %date% %time% by user %username% for database: %database%
echo.
echo.


if defined dupeKeyErrors (

  echo **** WARNING **** One or more index-creation statements may have FAILED due to duplicate key error! See above! Look for E11000 duplicate key error

  start cmd /k echo **** WARNING WARNING WARNING **** databaseX_createIndexes.cmd.....One or more index-creation statements may have FAILED due to duplicate key error!  If you ran script by double-clicking, then run again from command line to see detailed error message! Look for E11000 duplicate key error **** WARNING WARNING WARNING ****

) else (
  echo ALL DONE!  Eat your Oatmeal!
)

if exist %indexScriptLogPath% (
  del %indexScriptLogPath%
)

echo.
echo.
