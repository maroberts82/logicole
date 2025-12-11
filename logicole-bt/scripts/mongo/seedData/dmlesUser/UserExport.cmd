:: ====================================================================================
:: UserExport.cmd
:: ====================================================================================
start cmd /k echo *** You should NOT be running this script!  Edit RBAC and related data in Dev front-end and use updateRBACfromDev.cmd and copyDbFromDev.cmd to get your localhost DB in sync. ***

EXIT /B 0


call :initialize

:: ==========================================================================
::  **** Export Collections (DEVELOPERS, ADD YOUR NEW COLLECTIONS HERE) *****
:: ==========================================================================
call :export Element "_id,functionalArea,name,featureFlagRef" name
call :export Endpoint "_id,businessMethod,name,parameters,userMessage,logMessage,featureFlagRef,saveResultInHistory,functionalArea,saveParamtersInHistory" businessMethod
call :export FunctionalArea "_id,option,displayName,isActive,parentRef" displayName
call :export Permission "_id,name,functionalArea,description,updatedDate,updatedBy,endpointRefs,stateRefs,elementRefs,reportRefs" name
call :export Role "_id,name,assignedPermissions,roles,functionalArea,description,updatedDate,updatedBy,systemRole,isActive,nodeTypeRefs" name
call :export Services "_id,code,name,ServiceRegions" name
call :export State "_id,name,functionalArea,featureFlagRef" name
call :export Configuration "_id,owner,name,value" name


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
set failedMsg=
set zeroRecordsMsg=
set tempLog=UserExport.temp.log
echo.
echo Running UserExport.cmd...
echo If script hangs, look at %tempLog% ...MongoDB might not be running
echo.
echo Running UserExport.cmd... > %tempLog%
EXIT /B 0


:export
echo ... >> %tempLog% 2>&1
echo Running mongoexport of collection: %~1... >> %tempLog% 2>&1
mongoexport --db dmlesUser --collection %~1 --fields=%~2  --sort "{%~3: 1}" --pretty --out dmlesUser\%~1.json >> %tempLog% 2>&1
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
for /F "delims=" %%a in ('findstr Failed %tempLog%') do (set failedMsg=%%a)
for /F "delims=" %%a in ('findstr /c:"exported 0 records" %tempLog%') do (set zeroRecordsMsg=%%a)

if defined errorMsg (
    echo.
    echo  **** WARNING **** One or more exports encountered errors!  See above!
    echo.
    start cmd /k echo **** WARNING WARNING WARNING **** Export problems!!!  UserExport.cmd encountered at least one export ERROR!  If you ran script by double-clicking, then run again from command line to see detailed error message! **** WARNING WARNING WARNING ****
) else (
    if defined failedMsg (
        echo.
        echo  **** WARNING **** Something failed during exports!  See above!!!
        echo.
        start cmd /k echo **** WARNING WARNING WARNING **** Export problems!!!  UserExport.cmd encountered at least one export FAILURE!  If you ran script by double-clicking, then run again from command line to see details! **** WARNING WARNING WARNING ****
    ) else (
          if defined zeroRecordsMsg (
              echo.
              echo  **** WARNING **** At least one export had 0 records!!!  See above!!!
              echo.
            start cmd /k echo **** WARNING WARNING WARNING **** Export problems!!!  UserExport.cmd ran, but at least one export had 0 records!!!  If you ran script by double-clicking, then run again from command line to see details!!! **** WARNING WARNING WARNING ****
          ) else (
                echo.
                echo Export scripts appear to have completed without any errors.
                echo.
          )
   )
)
EXIT /B 0


:deleteTempLog
if exist %tempLog% (
  del %tempLog%
)
EXIT /B 0
