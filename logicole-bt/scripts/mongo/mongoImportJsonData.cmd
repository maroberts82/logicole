:: ==========================================================================================================================
:: Name:     mongoImportJsonData.cmd
::
:: Purpose:  Mongoimport LogiCole data from locally-stored JSON files.
::
:: Author:      DML-ES Software Team
::
:: Summary:
::    * Runs mongoimport of LogiCole seed data into local MongoDB server/instance and re-creates the indexes
::
::    * NOTE: data comes from JSON files here within this project!   Index definitions, as well.
::
:: Params
::     -- n/a
:: ==========================================================================================================================

@ECHO off

echo.
echo.
echo ===================================================================================================
echo  mongoImportJsonData.cmd script initiated %date% %time% by user %username%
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
set tgtSeedDataPath=
set tgtIndexPath=


:: ==================================================
::  Set variable values based on params entered
:: ==================================================
set tgtConnectionStr=localhost:27017
set tgtSeedDataPath=seedData
set tgtIndexPath=indexes


:: ==================================================
::  Build full connect verbiage for Target DB
:: ==================================================
set mongoTgtFullConnect=--host %tgtConnectionStr%


:: ==========================================================
::  Echo to the user about Target DB
:: ==========================================================
echo.
echo ......Target host info............... %tgtConnectionStr%
echo ......Target seed data path.......... %tgtSeedDataPath%
echo ......Indexes path................... %tgtIndexPath%
echo.


:: ==========================================================
::  Loop thru collection names file line by line, 
::  and then run imports into Target DB
:: ==========================================================
for /r /d %%d in ("%tgtSeedDataPath%\*") do (
	pushd %%d
	for /d %%v in ("%%d\*") do (
		pushd %%v
                echo.
                if "%%~nd" == "dmlesUser" (
                    echo.
                    echo **** Skipping dmlesUser database ****
                    echo.
                ) else ( 
		    echo ......Loading database..........%%~nd
                    echo.
		    for /R %%f in (*.json) do (
			    mongoimport %mongoTgtFullConnect% --db %%~nd -c %%~nf --drop --stopOnError %%f
			    set /a counter=0
			    set /a filename=%%f
			    for /f "usebackq" %%a in (`type "%%f" ^| find /c /v ""`) do (
				    set ^"testcmd=mongo %mongoTgtFullConnect% --quiet --eval "db = db.getSiblingDB('%%~nd');printjson(db.%%~nf.count())"^"
    				    for /f "usebackq" %%i in (`!testcmd!`) do (
					    if not %%a == %%i (
                                                echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
                                                echo WARNING....Possible Error Loading Collection    : %%~nd.%%~nf
						echo Number of Docs to be Loaded based on lines in the file : %%a 
						echo Number of Docs Loaded       : %%i
						:: echo Import Terminated.
						echo ~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~*~
						:: goto EXIT
                                                echo .
					    )
				    )
			    )
		    )
                )
		popd
	)
	popd
)

echo.
echo.
echo ==================================================================================================================
echo ......Creating indexes......running scripts in %tgtIndexPath% directory
echo ==================================================================================================================
echo.

echo
echo Apply ALL LogiCole index scripts
echo.

for %%i in (%tgtIndexPath%\createIndexes*.js) do (
   echo .........Running index creation script %%i
   echo.
   mongo < "%%i"
   echo.
)

echo.
echo.
echo.
:: ==================================================
::  Exit
:: ==================================================
:EXIT
