:: ==========================================================================================================================
:: Name:     mongoConvertNodeToOrganization
::
:: Purpose:  Node Replacement and GUID removal
::
:: Author:      DML-ES Software Team
::
:: Summary:
::    * Runs mongo js scripts on MongoDB server/instance creates a new collection Organization.  
::      Converts Node collection to Organization, replaces GUIDs and renames properties
:: Params
::     -- n/a
::
::
:: mongoConvertNodeToOrganization.cmd
:: ==========================================================================================================================

@ECHO off

echo.
echo.
echo ===================================================================================================
echo mongoConvertNodeToOrganization.cmd script initiated %date% %time% by user %username%

:: ==================================================
::  Deal with enabledextensions 
:: ==================================================
setlocal enableextensions enabledelayedexpansion


:: ==================================================
::  Clear out variable values 
::  (any junk left over from a previous run)
:: ==================================================
set connectionStr=
set orgScriptPath=

: ==================================================
::  Set variable values based on params entered
:: ==================================================
set connectionStr=localhost:27017
set orgScriptPath=updateData\dmlesOrganization


:: ==================================================
::  Build full connect verbiage for Target DB
:: ==================================================
set mongoTgtFullConnect=--host %connectionStr%

:: ==========================================================
::  Echo to the user about Target DB
:: ==========================================================
echo.
echo ......Target host info..........%connectionStr%
echo ......Script path..............%orgScriptPath%
echo.

:: ==================================================
::  Execute Convert Node Collections Script  TODO - needs work
:: ==================================================
echo.
echo ......Converting Node Collection.....
echo.
cd %orgScriptPath%
for %%i in (*.js) do (
  echo .
  echo .........Running convert node script %%i
  echo .
  mongo < "%%i"
  echo .
)
C:

echo.
echo.
echo.
:: ==================================================
::  Exit
:: ==================================================
:EXIT





