:: ====================================================================================
:: UserImport.cmd
:: ====================================================================================
start cmd /k echo *** You should NOT be running this script!  Edit RBAC and related data in Dev front-end and use updateRBACfromDev.cmd and copyDbFromDev.cmd to get your localhost DB in sync. ***

EXIT /B 0


call :initialize

:: ==========================================================================
::  **** Import Collections (DEVELOPERS, ADD YOUR NEW COLLECTIONS HERE) *****
:: ==========================================================================
call :import Element
call :import Endpoint
call :import FunctionalArea
call :import Permission
call :import Role
call :import Services
call :import State
call :import Configuration


:: ==========================================================================
:: Display log, look for errors, etc. and terminate program execution
:: ==========================================================================
call :echoLogOutputToScreen
call :checkForErrors
call :deleteTempLog

EXIT /B %ERRORLEVEL%



:: ==========================================================================
:: Define Functions
:: ==========================================================================

:initialize
@echo off
set errorMsg=
set failuresNumMsg=
set failedMsg=
set tempLog=UserImport.temp.log
echo.
echo Running UserImport.cmd...
echo If script hangs, look at %tempLog% ...MongoDB might not be running
echo.
echo Running UserImport.cmd... > %tempLog%
EXIT /B 0


:import
echo ... >> %tempLog% 2>&1
echo Running mongoimportof collection: %~1... >> %tempLog% 2>&1
mongoimport --db dmlesUser --collection %~1 --file dmlesUser\%~1.json --host localhost --port 27017 --drop >> %tempLog% 2>&1
echo ... >> %tempLog% 2>&1
EXIT /B 0


:echoLogOutputToScreen
echo.
echo.
for /F "tokens=* delims=" %%a in ('Type "%tempLog%"') do (
   echo %%a   
)
EXIT /B 0


:checkForErrors
for /F "delims=" %%a in ('findstr error %tempLog%') do (set errorMsg=%%a)
for /F "delims=" %%a in ('findstr failures %tempLog%') do (set failuresNumMsg=%%a)
for /F "delims=" %%a in ('findstr Failed %tempLog%') do (set failedMsg=%%a)

if defined errorMsg (
    echo.
    echo  **** WARNING **** One or more imports encountered errors!  Accordingly, index-creation skipped.  See above!!!
    echo.
    start cmd /k echo **** WARNING WARNING WARNING **** Import problems!!!  UserImport.cmd encountered at least one import ERROR!  Accordingly, index-creation skipped.  If you ran script by double-clicking, then run again from command line to see detailed error message! **** WARNING WARNING WARNING ****
) else (
    if defined failuresNumMsg (
        echo.
        echo  **** WARNING **** One or more failures were noted during imports!  Accordingly, index-creation skipped.  See above!!!
        echo.
        start cmd /k echo **** WARNING WARNING WARNING **** Import problems!!!  UserImport.cmd encountered at least one import FAILURE!  Accordingly, index-creation skipped. If you ran script by double-clicking, then run again from command line to see details! **** WARNING WARNING WARNING ****
    ) else (
          if defined failedMsg (
              echo.
              echo  **** WARNING **** Something failed during imports!  Accordingly, index-creation skipped.  See above!!!
              echo.
            start cmd /k echo **** WARNING WARNING WARNING **** Import problems!!!  UserImport.cmd ran but FAILED!  Accordingly, index-creation skipped.  If you ran script by double-clicking, then run again from command line to see details! **** WARNING WARNING WARNING ****
          ) else (
                echo.
                echo Import scripts appear to have completed without any errors.  Calling index creation script...
                echo.
                call userCreateIndexes.cmd
          )
   )
)
EXIT /B 0


:deleteTempLog
if exist %tempLog% (
  del %tempLog%
)
EXIT /B 0
