#!/bin/sh
#
# =====================================================================================================================================
# Name:    mongoLocalSeed.sh
#
# Purpose: Copy appropriate databases from DML-ES MongoDB DEV environment to localhost MongoDB environment
#               (For databases with very high amount of data, copy a sample only. For other databases, copy the whole thing.)
#
# Notes:   For each DB listed as a "dbFull":
#              * Script calls separate script to perform mongodump from source DB (DEV) and mongorestore to target DB (localhost)
#
#          For each DB listed as a "dbSample":
#              * Script calls separate script to perform mongoexport from source DB (DEV) and mongoimport to target DB (localhost)
#                   -- Via parameter, caller can define the # of records to export/import. Otherwise, default sampleRecordLimit value is used (usually 30,000)
#                   -- Via parameter, caller can define orgid for filtering dmlesCatalog.offer collection
#
#          Because the dbSample DBs are using export/import rather than dump/restore, make sure these DBs are not using rich BSON types like spatial, 
#          or else data copy might not be 100% accurate.  DBs that use rich BSON types should use dump/restore. (As of June 2020, we aren't using rich types).
#
#          After data is loaded, INDEXES will be created as follows:
#               * Scripts within the indexes subdirectory that start with "createIndex" will be run for all databases (or for a single database, if one is specified)
#
#          See "Set variable values" section below.  Tweak these params if Dev DB host changes, or DBs added.
#
# Parameters:
#  * Param 1: 
#             Override the default sampleRecordLimit sample to pull from large collections (e.g. entering 1000 would pull 1000 records)
#                OR
#             Specify orgIds for filtering dmlesCatalog.offer in format: orgids:NNNNNN,NNNNNN,NNNNNN  (all other collections will pull default sampleRecordLimit recs)
#
#  * Param 2: Single database to seed (rather than all the DBs listed in the script (e.g. dmlesEquipment))
#                OR
#             Specify orgIds for filtering dmlesCatalog.offer in format:  orgids:NNNNNN,NNNNNN,NNNNNN  (Will work in conjunction with first parameter)
#
#  * Param 3: Specify orgIds for filtering dmlesCatalog.offer in format:  orgids:NNNNNN,NNNNNN,NNNNNN (Will work in conjunction with first 2 parameters)
#
#  * PLEASE NOTE: if you use orgids filter, the offer collection will pull ALL the records for those orgids (override any record limit you have set)
#
# Calling examples:
#
#  Seed all listed DBs...use default rec limit for big collections........................................................  ./mongoLocalSeed.sh  
#  Seed all listed DBs...use default rec limit for big collections...filter dmlesCatalog.offer by orgId  W33DME...........  ./mongoLocalSeed.sh orgids:W33DME
#  Seed all listed DBs...use default rec limit for big collections...filter dmlesCatalog.offer by orgIds W33DME, N68292...  ./mongoLocalSeed.sh orgids:W33DME,N68292
   
#  Seed all listed DBs...use 1000-rec limit for big collections...........................................................  ./mongoLocalSeed.sh 1000
#  Seed all listed DBs...use 1000-rec limit for big collections......filter dmlesCatalog.offer by orgId W33DME............  ./mongoLocalSeed.sh 1000 orgids:W33DME
#  Seed all listed DBs...use 1000-rec limit for big collections......filter dmlesCatalog.offer by orgIds W33DME, N68292...  ./mongoLocalSeed.sh 1000 orgids:W33DME,N68292
#
#  Seed single DB........use 5000-rec limit for big collections............................................................. ./mongoLocalSeed.sh 5000 dmlesEquipment        
#  Seed single DB........use 5000-rec limit for big collections......filter dmlesCatalog.offer by orgId  W33DME............. ./mongoLocalSeed.sh 5000 dmlesCatalog orgids:W33DME    
#  Seed single DB........use 5000-rec limit for big collections......filter dmlesCatalog.offer by orgIds W33DME, N68292..... ./mongoLocalSeed.sh 5000 dmlesCatalog orgids:W33DME,N68292  
# =====================================================================================================================================================================================

current_time=`date`
current_user=`whoami`

echo
echo
echo =================================================================================================================================
echo mongoLocalSeed.sh script initiated ${current_time} by user ${current_user}
echo =================================================================================================================================

# ============================================================================
#  Clear out variable values (any junk left over from a previous run)
# ============================================================================
unset srcConnectionString
unset srcDbUsername
unset srcDbPassword
unset tgtConnectionString
unset dumpDirectoryPath
unset finalDumpFileDisposition
unset exportLogfileDisposition
unset dbDisposition
unset sampleRecordLimit
unset tgtIndexPath1_x
unset tgtIndexPath

unset arg1
unset arg1prefix
unset arg2
unset arg2prefix
unset arg3
unset arg3prefix
unset orgidFilter
runSingleDatabaseOnly=false

unset dbFull1
unset dbFull2
unset dbFull3
unset dbFull4
unset dbFull5
unset dbFull6
unset dbFull7
unset dbFull8
unset dbFull9
unset dbFull10
unset dbFull11
unset dbFull12
unset dbFull13
unset dbFull14
unset dbFull15
unset dbFull16
unset dbFull17
unset dbFull18
unset dbFull19
unset dbFull20
unset dbsToCopyFull
unset dbsToCopyFullString

unset dbSample1
unset dbSample2
unset dbSample3
unset dbSample4
unset dbSample5
unset dbSample6
unset dbSample7
unset dbSample8
unset dbSample9
unset dbSample10
unset dbSample11
unset dbSample12
unset dbSample13
unset dbSample14
unset dbSample15
unset dbSample16
unset dbSample17
unset dbSample18
unset dbSample19
unset dbSample20
unset dbsToCopySample
unset dbsToCopySampleString

# ===============================================================================
#  Set dump directory path, and create the directory if it is missing
# ===============================================================================
dumpDirectoryPath=c:/workspace/databases/temp

if [[ -d ${dumpDirectoryPath} ]] ; then
  :
else
  mkdir ${dumpDirectoryPath}
fi

# ===============================================================================
#  Set other variables   (NOTE: tweak these if Dev DB host changes or dbs added)
# ===============================================================================
#srcConnectionString=replDMLES01/dmeddb3201:27017,dmeddb3202:27017,dmeddb3203:27017
# Dev 3.0 database.
srcConnectionString=dmeddb3302:27017
srcDbUsername=svcMongoDevLocalSeed
srcDbPassword=S33dMePreeze...wd8t8

tgtConnectionString=localhost:27017
finalDumpFileDisposition=delete_dumpfiles
#finalDumpFileDisposition=leave_dumpfiles

exportLogfileDisposition=delete_logs
# exportLogfileDisposition=leave_logs

dbDisposition=fully_replace_db
#dbDisposition=dont_fully_replace_db

sampleRecordLimit=20000

tgtIndexPath=indexes

dbFull1=dmlesUser
dbFull2=dmlesFilemanager
dbFull3=dmlss
dbFull4=dmlesRealProperty
dbFull5=dmlesNotification
dbFull6=dmlesOrganization
#
#dbFull7=dmlesInternal
dbFull8=
dbFull9=
dbFull10=
dbFull11=
dbFull12=
dbFull13=
dbFull14=
dbFull15=
dbFull16=
dbFull17=
dbFull18=
dbFull19=
dbFull20=

dbSample1=dmlesCatalog
dbSample2=dmlesCommunications
dbSample3=dmlesEquipment
dbSample4=enterpriseCatalog
  #moved system to sample because of Application History - this can get big
dbSample5=dmlesSystem
dbSample6=dmlesSlep
dbSample7=asset
dbSample8=realPropertyPlan
dbSample9=spaceManagement
dbSample10=workOrder
# 3.0 database
dbSample11=sale
dbSample12=receipt
dbSample13=order
dbSample14=inventory
dbSample15=delivery
dbSample16=finance
dbSample17=catalog
dbSample18=assemblage
dbSample19=
dbSample20=

# ============================================================================
#  Build array of dbsToCopyFull
# ============================================================================
dbsToCopyFull=()
dbsToCopyFull+=("${dbFull1}")

if [ "${dbFull2}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull2}")
fi
if [ "${dbFull3}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull3}")
fi
if [ "${dbFull4}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull4}")
fi
if [ "${dbFull5}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull5}")
fi
if [ "${dbFull6}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull6}")
fi
if [ "${dbFull7}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull7}")
fi
if [ "${dbFull8}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull8}")
fi
if [ "${dbFull9}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull9}")
fi
if [ "${dbFull10}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull10}")
fi
if [ "${dbFull11}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull11}")
fi
if [ "${dbFull12}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull12}")
fi
if [ "${dbFull13}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull13}")
fi
if [ "${dbFull14}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull14}")
fi
if [ "${dbFull15}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull15}")
fi
if [ "${dbFull16}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull16}")
fi
if [ "${dbFull17}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull17}")
fi
if [ "${dbFull18}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull18}")
fi
if [ "${dbFull19}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull19}")
fi
if [ "${dbFull20}" != "" ] ; then 
  dbsToCopyFull+=("${dbFull20}")
fi

dbsToCopyFullString=""
for dbFull in ${dbsToCopyFull[@]}; do
  dbsToCopyFullString="${dbsToCopyFullString} ${dbFull}"
done

# ============================================================================
#  Build array of dbsToCopySample
# ============================================================================
dbsToCopySample=()
dbsToCopySample+=("${dbSample1}")

if [ "${dbSample2}" != "" ] ; then 
  dbsToCopySample+=("${dbSample2}")
fi
if [ "${dbSample3}" != "" ] ; then 
  dbsToCopySample+=("${dbSample3}")
fi
if [ "${dbSample4}" != "" ] ; then 
  dbsToCopySample+=("${dbSample4}")
fi
if [ "${dbSample5}" != "" ] ; then 
  dbsToCopySample+=("${dbSample5}")
fi
if [ "${dbSample6}" != "" ] ; then 
  dbsToCopySample+=("${dbSample6}")
fi
if [ "${dbSample7}" != "" ] ; then 
  dbsToCopySample+=("${dbSample7}")
fi
if [ "${dbSample8}" != "" ] ; then 
  dbsToCopySample+=("${dbSample8}")
fi
if [ "${dbSample9}" != "" ] ; then 
  dbsToCopySample+=("${dbSample9}")
fi
if [ "${dbSample10}" != "" ] ; then 
  dbsToCopySample+=("${dbSample10}")
fi
if [ "${dbSample11}" != "" ] ; then 
  dbsToCopySample+=("${dbSample11}")
fi
if [ "${dbSample12}" != "" ] ; then 
  dbsToCopySample+=("${dbSample12}")
fi
if [ "${dbSample13}" != "" ] ; then 
  dbsToCopySample+=("${dbSample13}")
fi
if [ "${dbSample14}" != "" ] ; then 
  dbsToCopySample+=("${dbSample14}")
fi
if [ "${dbSample15}" != "" ] ; then 
  dbsToCopySample+=("${dbSample15}")
fi
if [ "${dbSample16}" != "" ] ; then 
  dbsToCopySample+=("${dbSample16}")
fi
if [ "${dbSample17}" != "" ] ; then 
  dbsToCopySample+=("${dbSample17}")
fi
if [ "${dbSample18}" != "" ] ; then 
  dbsToCopySample+=("${dbSample18}")
fi
if [ "${dbSample19}" != "" ] ; then 
  dbsToCopySample+=("${dbSample19}")
fi
if [ "${dbSample20}" != "" ] ; then 
  dbsToCopySample+=("${dbSample20}")
fi

dbsToCopySampleString=""
for dbSample in ${dbsToCopySample[@]}; do
  dbsToCopySampleString="${dbsToCopySampleString} ${dbSample}"
done


# ============================================================================
# Convert inbound args to variables
# ============================================================================
if [ "${1}" == "" ] ;then
   unset arg1
else
   arg1=${1}
fi

if [ "${2}" == "" ] ;then
   unset arg2
else
   arg2=${2}
fi

if [ "${3}" == "" ] ;then
   unset arg3
else
   arg3=${3}
fi

# ============================================================================
# Handle arg1 (either limit total number of recs, or orgIds filter)
# ============================================================================
if [ "${arg1}" == "" ] ; then
  :
else
  arg1prefix=${arg1:0:7}
  #echo arg1prefix is $arg1prefix

  if [ "${arg1prefix}" == "orgids:" ] || [ "${arg1prefix}" == "orgIds:" ] ; then
      orgIdFilter=${arg1:7}
  elif [[ ${arg1} =~ ^[0-9]+$ ]] ; then
      sampleRecordLimit=${arg1} 
  else
      echo "Invalid parameter '${arg1}' entered for first argument...must be either orgids filter or number of records"
      echo
      exit
  fi
fi
  
# ============================================================================
# Handle arg2 and arg3 (only do 1 database, and/or orgid filter)
# ============================================================================
if [ "${arg2}" == "" ] ; then
  :
else
  arg2prefix=${arg2:0:7}  
  #echo arg2prefix is $arg2prefix

  if [ "${arg2prefix}" == "orgids:" ] || [ "${arg2prefix}" == "orgIds:" ]; then
     orgIdFilter=${arg2:7}
  else
     dbsToCopySample=()
     dbsToCopySample+=("${arg2}")
     dbsToCopySampleString=${arg2}
     dbsToCopyFull=()
     dbsToCopyFullString=
     runSingleDatabaseOnly=true

     if [ "${arg3}" == "" ] ; then
       :
     else
       arg3prefix=${arg3:0:7}

       if [ "${arg3prefix}" == "orgids:" ] || [ "${arg3prefix}" == "orgIds:" ]; then
          orgIdFilter=${arg3:7}
       else
          echo "Invalid parameter '${arg3}' entered for third argument...must be orgids filter"
          echo
          exit
       fi
     fi
  fi
fi

# ============================================================================
#  Enlighten the user
# ============================================================================
echo
echo srcConnectionString..................................... ${srcConnectionString}
echo srcDbUsername........................................... ${srcDbUsername}
echo tgtConnectionString..................................... ${tgtConnectionString}
echo DBs to copy IN FULL..................................... ${dbsToCopyFullString}
echo DBs to copy PARTIAL DATA SAMPLE......................... ${dbsToCopySampleString}
echo orgIds filter, if applicable \(for dmlesCatalog.offer\)... ${orgIdFilter}
echo Record limit for PARTIAL DATA SAMPLE.................... ${sampleRecordLimit}
echo Directory for index scripts............................. ${tgtIndexPath}
echo Dumpfile/Exportfile action preference................... ${finalDumpFileDisposition}
echo Export logfile action preference........................ ${exportLogfileDisposition}
echo Dump and Export local directory......................... ${dumpDirectoryPath}
echo
echo
echo OK then...GET ON YOUR BIKES AND RIDE.............
echo
echo
echo

# ============================================================================
#  Loop through dbsToCopyFull and call other script to copy DBs in full
# ============================================================================
for f in ${dbsToCopyFull[@]}; do
  if [ "${f}" != "" ] ; then
     ./mongoDumpAndRestore.sh ${srcConnectionString} ${f} ${srcDbUsername} ${srcDbPassword} ${tgtConnectionString} ${f} NOT_APPLICABLE NOT_APPLICABLE ${dumpDirectoryPath} ${finalDumpFileDisposition} ${dbDisposition}
  fi
done

echo
echo

# ===================================================================================================================
#  Loop through dbsToCopySample and call other script to copy DBs w/sample recs limit and orgId filter, if applicable
# ===================================================================================================================
for s in ${dbsToCopySample[@]}; do
  if [ "${s}" != "" ] ; then
     ./mongoExportAndImportWithLimit.sh ${srcConnectionString} ${s} ${srcDbUsername} ${srcDbPassword} ${tgtConnectionString} ${s} NOT_APPLICABLE NOT_APPLICABLE ${sampleRecordLimit} ${dumpDirectoryPath} ${finalDumpFileDisposition} ${exportLogfileDisposition} ${orgIdFilter}
  fi
done

echo
echo
echo ==================================================================================================================
echo ......Creating indexes......running scripts in ${tgtIndexPath} directory
echo ==================================================================================================================
echo

if [ "${runSingleDatabaseOnly}" == "true" ] ; then
   echo
   echo Create LogiCole indexes for database: ${dbsToCopySample}
   echo

   if [ -f ${tgtIndexPath}/createIndexes_${dbsToCopySample}.js ] ; then
        mongo < ${tgtIndexPath}/createIndexes_${dbsToCopySample}.js
   else
        echo ................Index creation script not found for database: ${dbsToCopySample}
   fi
else
   echo
   echo Apply ALL LogiCole index scripts
   echo
   for i in ${tgtIndexPath}/createIndexes*.js; do
        echo .........Running index creation script ${i}
        echo
        mongo < "${i}"
        echo
   done
fi

echo
echo
echo
echo ALL DONE. Eat your oatmeal.
echo
