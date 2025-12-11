#!/bin/sh
#
# =====================================================================================================================================
# Name:     mongoDumpAndRestore.sh
#
# Purpose:  Mongodump (backup) a single database, then mongorestore it to another MongoDB server/instance
#           
# Notes:    On the new instance, collections WILL BE fully replaced by the restored data    
#             -- Existing collection gets dropped, then replaced by new collection
#                  ---- Collections NOT included in the mongodump won't get dropped    
#
# Summary:
#    * Will run mongodump backup of specified DB from specified MongoDB server/instance 
#            (collection by collection, with up to 2 retries if X509 SSL errors occur)
#    * Will run mongorestore of DB that was just backed up, into specified MongoDB server/instance (collection by collection)
#
# Params
#     -- Param 1:  MongoDB source database connection string
#     -- Param 2:  MongoDB source DB name
#     -- Param 3:  Source DB username (enter NOT_APPLICABLE for DB that doesn't have security applied)
#     -- Param 4:  Source DB password (enter NOT_APPLICABLE for DB that doesn't have security applied)
#     -- Param 5:  MongoDB target database connection string
#     -- Param 6:  MongoDB target DB name
#     -- Param 7:  Target DB username (enter NOT_APPLICABLE for DB that doesn't have security applied)
#     -- Param 8:  Target DB password (enter NOT_APPLICABLE for DB that doesn't have security applied)
#     -- Param 9:  Directory path for Mongodump file
#     -- Param 10: What to do with Mongodump files when done (leave_dumpfiles, zip_dumpfiles or delete_dumpfiles)
#     -- Param 11: What to do with logfiles when done \(leave_logs or delete_logs\)
#
# Calling examples:
#  ./mongoDumpAndRestore.sh replDMLES01/dmeddb3201:27017,dmeddb3202:27017,dmeddb3203:27017 dmlesFilemanager sourceDbUsername sourceDbPassword localhost:27017 dmlesFilemanager NOT_APPLICABLE NOT_APPLICABLE c:/workspace/databases/temp delete_dumpfiles fully_replace_db
# =====================================================================================================================================

current_time=`date`
current_user=`whoami`

echo
echo
echo ===================================================================================================
echo mongodumpAndRestore.sh script initiated ${current_time} by user ${current_user}
echo

# =====================================================================
#  Clear out variable values \(any junk left over from a previous run\)
# ====================================================================
unset srcConnectionStr
unset srcDbName
unset srcDbUsername
unset srcDbPassword

unset tgtConnectionStr
unset tgtDbName
unset tgtDbUsername
unset tgtDbPassword

unset dumpDirectoryPath
unset dumpDirectoryFullPath

unset finalDumpFileDisp
unset finalLogFileDisp

unset srcDbIsSecure
unset tgtDbIsSecure

unset useDbCommand
unset getCollNamesCommand
unset collectionNamesFile

unset process_this_line
unset substr2
unset substr3
unset substr6
unset substr7
unset substr8
unset substr10
unset substr13
unset substr14

unset collectionName
unset collectionBsonFile
unset collectionLogFile
unset collectionLogFileRetry
unset collectionLogFileRetry2

# ==================================================
#  Set variable values based on params entered
# ==================================================
srcConnectionStr=$1
srcDbName=$2

if [ "${3}" == "NOT_APPLICABLE" ]; then
    srcDbIsSecure=no
else 
    srcDbIsSecure=yes
    srcDbUsername=$3
    srcDbPassword=$4
fi

tgtConnectionStr=$5
tgtDbName=$6

if [ "${7}" == "NOT_APPLICABLE" ]; then
   tgtDbIsSecure=no
else
   tgtDbIsSecure=yes
   tgtDbUsername=$7
   tgtDbPassword=$8
fi

dumpDirectoryPath=${9}
finalDumpFileDisp=${10}
finalLogFileDisp=${11}

# =====================================================================
#  Error out if insufficient or invalid params and set other values
# =====================================================================
if [ "${dumpDirectoryPath}" == "" ] ; then
   echo Insufficient parameters entered
   exit
fi

dumpDirectoryFullPath=${dumpDirectoryPath}/${srcDbName}

if [ "${finalDumpFileDisp}" == "" ] ; then
   finalDumpFileDisp=delete_dumpfiles
elif  [ "${finalDumpFileDisp}" != "leave_dumpfiles" ] && [ "${finalDumpFileDisp}" != "delete_dumpfiles" ] ; then
   finalDumpFileDisp=delete_dumpfiles
fi

if [ "${finalLogFileDisp}" == "" ] ; then
   finalLogFileDisp=delete_logs
elif  [ "${finalLogFileDisp}" != "leave_logs" ] && [ "${finalLogFileDisp}" != "delete_logs" ] ; then
   finalLogFileDisp=delete_logs
fi

# =====================================================================
#  Build full connect verbiage for Source DB
# =====================================================================
if [ "${srcDbIsSecure}" == "yes" ]; then
   mongoSrcFullConnect="--ssl --host ${srcConnectionStr} --sslAllowInvalidCertificates --sslAllowInvalidHostnames -u ${srcDbUsername} -p ${srcDbPassword} --authenticationDatabase admin"
else
   mongoSrcFullConnect="--ssl --host ${srcConnectionStr}"
fi

# =====================================================================
#  Build full connect verbiage for Target DB
# =====================================================================
if [ "${tgtDbIsSecure}" == "yes" ]; then
   mongoTgtFullConnect="--host ${tgtConnectionStr} --sslAllowInvalidCertificates --sslAllowInvalidHostnames -u ${tgtDbUsername} -p ${tgtDbPassword} --authenticationDatabase admin"
else
   mongoTgtFullConnect="--host ${tgtConnectionStr}"
fi

# ==================================================
#  Provide information to the user
# ==================================================
echo
echo ...Source host info....... ${srcConnectionStr}
echo ...Source Database is..... ${srcDbName}

if [ "${srcDbIsSecure}" == "yes" ]; then
   echo ...Source DB Security..... SECURE...using login credentials passed to script
else
   echo ...Source DB Security..... NOT SECURE...no login credentials needed
fi

echo
echo ...Target host info....... ${tgtConnectionStr}
echo ...Target Database is..... ${tgtDbName}

if [ "$tgtDbIsSecure" == "yes" ]; then
    echo ...Target DB is secure...using login credentials passed to script
else
    echo ...Target DB Security..... NOT SECURE...no login credentials needed
fi

echo ...finalDumpFileDisp...... $finalDumpFileDisp
echo ...finalLogFileDisp....... $finalLogFileDisp
echo ===================================================================================================

# =====================================================================
#  Connect to Source DB, write out Collection names to file
# =====================================================================
useDbCommand="use ${srcDbName}"
getCollNamesCommand="db.getCollectionNames().forEach(function(doc) {print(doc)});"
collectionNamesFile=${dumpDirectoryPath}/collectionNames_${srcDbName}.txt

echo
echo Write collection names to file... ${collectionNamesFile}

mongo ${mongoSrcFullConnect} <<EOF > ${collectionNamesFile}
  ${useDbCommand}
  ${getCollNamesCommand} 
EOF

# ==============================================================================================
#  Loop thru collection names file line by line, filter out lines that are NOT collection names.
#  Then, run mongodumps from Source DB, and run mongorestores into Target DB.
# ==============================================================================================
echo
echo Process each collection...
echo

while IFS= read -r line 
do
  process_this_line=true

  substr2=${line:0:2}
  substr3=${line:0:3}
  substr6=${line:0:6}
  substr7=${line:0:7}
  substr8=${line:0:8}
  substr10=${line:0:10}
  substr13=${line:0:13}
  substr14=${line:0:14}

  if [ "${substr2}" == "20" ] || [ "${substr3}" == "bye"  ] || [ "${substr6}" == "dmeddb" ] || [ "${substr7}" == "WARNING" ] || [ "${substr12}" == "?replicaSet=" ] || [ "${substr7}" == "MongoDB" ] || [ "${substr8}" == "Implicit" ] || [ "${substr14}" == "switched to db" ] || [ "${substr10}" == "connecting" ] || [ "${substr14}" == "system.profile" ] ; then
    process_this_line=false
  fi

  if [ "${process_this_line}" == "true" ] ; then

           # set collection name...trim strange character, perhaps linefeed, off the right edge
     collectionName=${line::-1}

           # populate other filename vars
     collectionBsonFile=${dumpDirectoryFullPath}/${collectionName}.bson
     collectionLogFile=${dumpDirectoryPath}/${collectionName}.log
     collectionLogFileRetry=${dumpDirectoryPath}/${collectionName}_retry.log
     collectionLogFileRetry2=${dumpDirectoryPath}/${collectionName}_retry2.log

     echo
     echo =================================================
     echo ${srcDbName}.${collectionName}
     echo =================================================

     echo Mongodumping...
     mongodump ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} -o=${dumpDirectoryPath} --verbose > ${collectionLogFile} 2>&1

     if grep "findstr X509_STORE_add_cert" ${collectionLogFile}; then

        echo MongoDump ERROR may have occurred...SSL error...RETRYING...

        mongodump ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} -o=${dumpDirectoryPath} --verbose > ${collectionLogFileRetry} 2>&1

        if grep "findstr X509_STORE_add_cert" ${collectionLogFileRetry}; then

             echo MongoDump ERROR may have occurred on RETRY...SSL error...RETRYING AGAIN...

             mongodump ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} -o=${dumpDirectoryPath} --verbose > ${collectionLogFileRetry2} 2>&1

             if grep "findstr X509_STORE_add_cert" ${collectionLogFileRetry2}; then

                  echo MongoDump ERROR may have occurred on SECOND RETRY...SSL error...UNSUCCESSFUL
             else
                  echo MongoDump SECOND RETRY appears to have been SUCCESSFUL
             fi
        else
             echo MongoDump RETRY appears to have been successful
        fi
     else
        echo MongoDump appears to have been SUCCESSFUL
     fi

     echo
     echo Mongorestoring into Target DB...
     echo

     mongorestore ${mongoTgtFullConnect} -d=${tgtDbName} -c=${collectionName} --drop ${collectionBsonFile}
  fi
done < "${collectionNamesFile}"

# =====================================================================
# Delete dump files if requested by caller
# =====================================================================
if [ "${finalDumpFileDisp}" == "delete_dumpfiles" ] ; then
    if [ -d ${dumpDirectoryFullPath} ] ; then
       rm -rf ${dumpDirectoryFullPath}
    fi
fi

# =====================================================================
# Delete collection names file and log files if requested by caller
# =====================================================================
if [ "${finalLogFileDisp}" == "delete_logs" ] ; then
   if ls ${collectionNamesFile} 1> /dev/null 2>&1; then
      rm ${collectionNamesFile};
   fi
   if ls ${dumpDirectoryPath}/*.log 1> /dev/null 2>&1; then
     rm ${dumpDirectoryPath}/*.log 
   fi
fi

# ==================================================
#  Finished!  Rock n Roll!
# ==================================================