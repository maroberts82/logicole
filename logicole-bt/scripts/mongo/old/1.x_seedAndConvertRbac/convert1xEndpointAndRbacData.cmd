:: ==========================================================================================================================
:: Name:     convert1xEndpointAndRbacData.cmd
::
:: Purpose:  Converts dmlesUser Endpoint and RBAC data from 1.x format into 2.x format
::
:: Author:      DML-ES Software Team
::
:: Summary:
::    * Runs conversion of Endpoint, Element, State, Permission, Role, and FunctionalArea collections
::
:: Params
::     -- n/a
:: ==========================================================================================================================

@ECHO off

echo.
echo.
echo ===================================================================================================
echo convert1xEndpointAndRbacData.cmd script initiated %date% %time% by user %username%
echo.

:: ==================================================
::  Deal with enabledextensions 
:: ==================================================
setlocal enableextensions enabledelayedexpansion


:: ==================================================
::  Clear out variable values 
::  (any junk left over from a previous run)
:: ==================================================
set tgtConnectionStr=
set tgtEndpointScript=
set tgtFunctionalAreaScript=
set tgtRbacScript=


:: ==================================================
::  Set variable values based on params entered
:: ==================================================
set tgtConnectionStr=localhost:27017
set tgtEndpointScript=dmlesUser\convertEndpoints.js
set tgtFunctionalAreaScript=dmlesUser\functionalArea.js
set tgtRbacScript=dmlesUser\Role-Permission-State-Element_FA_Updates.js


:: ==================================================
::  Build full connect verbiage for Target DB
:: ==================================================
set mongoTgtFullConnect=--host %tgtConnectionStr%

echo.
echo ==================================================================================
echo ......Converting endpoints......%tgtEndpointScript%
echo ==================================================================================
echo.
mongo %mongoTgtFullConnect% --quiet %tgtEndpointScript%
if not %ERRORLEVEL% == 0 (
	echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
	echo Error Convert Endpoints Failed
	echo Return Code : %%a
	echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
	goto EXIT
) else (
        echo.
        echo Completed OK
        echo.
)

echo.
echo ==================================================================================
echo ......functional area updates......%tgtFunctionalAreaScript%
echo ==================================================================================
echo.
mongo %mongoTgtFullConnect% --quiet %tgtFunctionalAreaScript%
if not %ERRORLEVEL% == 0 (
	echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
	echo Error functional area updates Failed
	echo Return Code : %%a
	echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
	goto EXIT
) else (
        echo.
        echo Completed OK
        echo.
)

echo.
echo ==================================================================================
echo ......RBAC Updates......%tgtRbacScript%
echo ==================================================================================
echo.
mongo %mongoTgtFullConnect% --quiet %tgtRbacScript%
if not %ERRORLEVEL% == 0 (
	echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
	echo Error RBAC Updates Failed
	echo Return Code : %%a
	echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
	goto EXIT
) else (
        echo.
        echo Completed OK
        echo.
)


echo.
echo.
echo.
:: ==================================================
::  Exit
:: ==================================================
:EXIT
