:: =================================================================================================================================================
:: Name:    1.x-mongoLocalSeed.cmd
::
:: Purpose: Copy appropriate databases from LogiCole 1.x MongoDB Dev environment to localhost 2.0 environment
::          (For databases with very high amount of data, copy a sample only. For other databases, copy the whole thing.)
::
:: Notes:   For each DB listed as a "dbFull":
::                  Script calls separate script to perform mongodump from source DB (Dev) and mongorestore to target DB (localhost)
::
::          For each DB listed as a "dbSample":
::                  Script calls separate script to perform mongoexport from source DB (Dev) and mongoimport to target DB (localhost)
::                        (Variable sampleRecordLimit defines the # of records to export/import)
::
::          Because the dbSample DBs are using export/import rather than dump/restore, make sure these DBs are not using rich BSON types like spatial, 
::          or else data copy might not be 100% accurate!   DBs that use rich BSON types should be in "dbFull" and use dump/restore.
::
::          All 1.x indexes get re-created at the end.
::
:: Parameters:   1 --    override the default MAX sample to pull from large collections (default is currently set sampleRecordLimit=30000) using 1000 would pull a thousand records.
::
::               2 --    colon seperated list of collections to override or NULL for ALL that are known by this script - dbSample1, etc...
::
::
:: Author:  DML-ES Software Team
::
:: Note:    See "Set variable values" section below.  Tweak these params if Dev DB host changes, or DBs added.
:: =================================================================================================================================================

@ECHO off

echo.
echo.
echo 1.x-mongoLocalSeed.cmd script initiated %date% %time% by user %username% 
echo.


:: ===================================================
::  Clear out variable values (so no junk left over
::  from a previous run)
:: ===================================================
set srcConnectionString=
set srcDbUsername=
set srcDbPassword=
set tgtConnectionString=
set dumpDirectoryPath=
set finalDumpFileDisposition=
set exportLogfileDisposition=
set dbDisposition=
set sampleRecordLimit=

set parentScriptDirectoryAbsPath=
set tgtIndexPath1_x=

set dbFull1=
set dbFull2=
set dbFull3=
set dbFull4=
set dbFull5=
set dbFull6=
set dbFull7=
set dbFull8=
set dbFull9=
set dbFull10=
set dbFull11=
set dbFull12=
set dbFull13=
set dbFull14=
set dbFull15=
set dbFull16=
set dbFull17=
set dbFull18=
set dbFull19=
set dbFull20=
set dbsToCopyFull=
set dbSample1=
set dbSample2=
set dbSample3=
set dbSample4=
set dbSample5=
set dbSample6=
set dbSample7=
set dbSample8=
set dbSample9=
set dbSample10=
set dbSample11=
set dbSample12=
set dbSample13=
set dbSample14=
set dbSample15=
set dbSample16=
set dbSample17=
set dbSample18=
set dbSample19=
set dbSample20=
set dbsToCopySample=


:: ======================================================================
::  Set variable values  
::
::    (NOTE: tweak these if Dev DB host changes or dbsToCopyFull added)
:: ======================================================================
set srcConnectionString=replDMLES01/dmeddb3001:27017,dmeddb3002:27017,dmeddb3003:27017,dmeddb3004:27017dmeddb3005:27017,dmeddb3006:27017
set srcDbUsername=svcMongoDevLocalSeed
set srcDbPassword=S33dMePreeze...wd8t8

set tgtConnectionString=localhost:27017
set dumpDirectoryPath=c:\workspace\databases\mongodb-2-0\data\temp
set finalDumpFileDisposition=delete_dumpfiles
::set finalDumpFileDisposition=leave_dumpfiles

set exportLogfileDisposition=delete_logs
::set exportLogfileDisposition=leave_logs

set dbDisposition=fully_replace_db
::set dbDisposition=dont_fully_replace_db

set sampleRecordLimit=30000

set parentScriptDirectoryAbsPath=C:\workspace\logicole-bt\scripts\mongo
set tgtIndexPath1_x=C:\workspace\logicole-bt\scripts\mongo\indexes\1-x-indexes


set dbFull1=dmlesSeller
set dbFull2=dmlesSystem
set dbFull3=dmlesUser
set dbFull4=dmlesFinance
set dbFull5=dmlesBuyer
set dbFull7=dmlesOrganization
set dbFull8=dmlesFilemanager
set dbFull9=dmlesInventory
set dbFull10=dmlesNotification
set dbFull11=dmlesInternal
set dbFull12=dmlesSlep
set dbFull13=
set dbFull14=
set dbFull15=
set dbFull16=
set dbFull17=
set dbFull18=
set dbFull19=
set dbFull20=

set dbSample1=dmlesCatalog
set dbSample2=enterpriseCatalog
set dbSample3=dmlesEquipment
set dbSample4=
set dbSample5=
set dbSample6=
set dbSample7=
set dbSample8=
set dbSample9=
set dbSample10=
set dbSample11=
set dbSample12=
set dbSample13=
set dbSample14=
set dbSample15=
set dbSample16=
set dbSample17=
set dbSample18=
set dbSample19=
set dbSample20=


:: ===================================================
::  Build array of dbsToCopyFull based on params
:: ===================================================
set dbsToCopyFull=%dbFull1%

if "%dbFull2" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull2%
)
if "%dbFull3" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull3%
)
if "%dbFull4" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull4%
)
if "%dbFull5" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull5%
)
if "%dbFull6" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull6%
)
if "%dbFull7" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull7%
)
if "%dbFull8" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull8%
)
if "%dbFull9" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull9%
)
if "%dbFull10" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull10%
)
if "%dbFull11" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull11%
)
if "%dbFull12" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull12%
)
if "%dbFull13" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull13%
)
if "%dbFull14" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull14%
)
if "%dbFull15" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull15%
)
if "%dbFull16" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull16%
)
if "%dbFull17" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull17%
)
if "%dbFull18" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull18%
)
if "%dbFull19" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull19%
)
if "%dbFull20" neq "" (
  set dbsToCopyFull=%dbsToCopyFull% %dbFull20%
)


:: ===================================================
::  Build array of dbsToCopySample based on params
:: ===================================================
set dbsToCopySample=%dbSample1%

if "%dbSample2" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample2%
)
if "%dbSample3" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample3%
)
if "%dbSample4" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample4%
)
if "%dbSample5" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample5%
)
if "%dbSample6" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample6%
)
if "%dbSample7" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample7%
)
if "%dbSample8" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample8%
)
if "%dbSample9" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample9%
)
if "%dbSample10" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample10%
)
if "%dbSample11" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample11%
)
if "%dbSample12" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample12%
)
if "%dbSample13" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample13%
)
if "%dbSample14" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample14%
)
if "%dbSample15" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample15%
)
if "%dbSample16" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample16%
)
if "%dbSample17" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample17%
)
if "%dbSample18" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample18%
)
if "%dbSample19" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample19%
)
if "%dbSample20" neq "" (
  set dbsToCopySample=%dbsToCopySample% %dbSample20%
)


:: ===================================================
::  Enlighten the user
:: ===================================================
echo.
echo.
echo srcConnectionString: %srcConnectionString%
echo.
echo srcDBUsername: %srcDBUsername%
echo.
echo tgtConnectionString: %tgtConnectionString%
echo.
echo Databases to copy IN FULL: %dbsToCopyFull%
echo.
echo Databases to copy PARTIAL DATA SAMPLE: %dbsToCopySample%
echo.
echo Parent script path: %parentScriptDirectoryAbsPath%
echo.
echo Index script path: %tgtIndexPath1_x%
echo.
echo Record limit for PARTIAL DATA SAMPLE: %sampleRecordLimit%
echo.
echo Dumpfile/Exportfile action preference: %finalDumpFileDisposition%
echo.
echo Export logfile action preference: %exportLogfileDisposition%
echo.
echo OK then...GET ON YOUR BIKES AND RIDE!
echo.
echo.
echo.

:: overide the default limit to ARG 1
::
if "%1%" neq "" (
  set sampleRecordLimit=%~1
)

:: Only do 1 database if ARG 2
::
if "%2%" neq "" (
  set dbsToCopySample=
  set dbsToCopyFull=
  call %parentScriptDirectoryAbsPath%\mongoexportAndImportRecLimit.cmd "%srcConnectionString%" %~2 %srcDbUsername% %srcDbPassword% %tgtConnectionString% %~2 NOT_APPLICABLE NOT_APPLICABLE %sampleRecordLimit% %dumpDirectoryPath% %finalDumpFileDisposition% %exportLogfileDisposition%
)


:: ============================================================================
::  Loop throughdbsToCopyFull and call other script to copy DBs in full
:: ============================================================================
(for %%p in (%dbsToCopyFull%) do (
   if %%p neq "" (
     call %parentScriptDirectoryAbsPath%\mongodumpAndRestore.cmd "%srcConnectionString%" %%p %srcDbUsername% %srcDbPassword% %tgtConnectionString% %%p NOT_APPLICABLE NOT_APPLICABLE %dumpDirectoryPath% %finalDumpFileDisposition% %dbDisposition%
   )
))

:: ============================================================================
::  Loop dbsToCopySample and call other script to copy DBs w/sample recs limit
:: ============================================================================
(for %%p in (%dbsToCopySample%) do (
   if %%p neq "" (
     call %parentScriptDirectoryAbsPath%\mongoexportAndImportRecLimit.cmd "%srcConnectionString%" %%p %srcDbUsername% %srcDbPassword% %tgtConnectionString% %%p NOT_APPLICABLE NOT_APPLICABLE %sampleRecordLimit% %dumpDirectoryPath% %finalDumpFileDisposition% %exportLogfileDisposition%
   )
))

Echo.
Echo.
Echo =================================================================================================
Echo ......Creating 1.x indexes......running scripts in %tgtIndexPath1_x% directory
Echo =================================================================================================
Echo.

if "%2%" equ "" (
   echo.
   echo Apply ALL LogiCole 1.x index scripts
   echo.
   for %%i in (%tgtIndexPath1_x%\*.js) do (
      echo.
      echo .........Running index creation script %%i
      echo.
      mongo < "%%i"
      echo.
   )
) else (
   echo.
   echo Create LogiCole 1.x indexes for database: %2
   echo.
  
   if exist  %tgtIndexPath1_x%\crIndexes_%2.js (
       mongo < %tgtIndexPath1_x%\"crIndexes_"%2".js"
   ) else (
       echo ................1.x index creation script not found for database: %2
   )

   echo.
)
Echo.
Echo.
Echo.
Echo Done...

:: ==================================================
::  Finished!  Rock n Roll!
:: ==================================================
ECHO on
@EXIT /B 0
