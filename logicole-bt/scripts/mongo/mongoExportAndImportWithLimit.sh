#!/bin/sh
#
# ==========================================================================================================================
# Name:     mongoExportAndImportWithLimit.sh
#
# Purpose:  Mongoexport each collection in a single database---WITH LIMITED NUMBER OF RECORDS---
#                                                     then mongoimport it to another DB in another MongoDB server/instance
#           
# Notes:    You can, optionally, specify comma-delimited list of orgIds (param 13), which will be used to filter records for 
#           dmlesCatalog.offer collection (instead of the record limit, for that collection only).
#
#           In the target DB instance, collections WILL BE fully replaced by the restored data    
#             -- Existing collection gets dropped, then replaced by new collection
#                  ---- Collections NOT included in the mongoexport won't get dropped    
#
#           This DOES use export/import, rather than dump/restore, so not the best choice if your DB has rich BSON types
#
#           The connection to the source DB will be retried up to 2 times if SSL errors occur.  
#           If errors occur, on-screen display notifies the user.
#
#           Make sure you have MongoDB installed locally.
#           Make sure you have the following directory on your computer:  C:\data\temp
#
# Summary:
#    * Will run mongoexport of each collection in the specified DB from specified MongoDB server/instance
#             -- Will apply record limit based on param
#             -- Will apply orgIds filter on dmlesCatalog.offer, if applicable
#    * Will run mongoimport of DB that was just exported, into specified MongoDB server/instance
#
# Parameters:
#     -- Param 1:  MongoDB source database connection string
#     -- Param 2:  MongoDB source DB name
#     -- Param 3:  Source DB username \(enter NOT_APPLICABLE for DB that doesn't have security applied\)
#     -- Param 4:  Source DB password \(enter NOT_APPLICABLE for DB that doesn't have security applied\)
#     -- Param 5:  MongoDB target database connection string
#     -- Param 6:  MongoDB target DB name
#     -- Param 7:  Target DB username \(enter NOT_APPLICABLE for DB that doesn't have security applied\)
#     -- Param 8:  Target DB password \(enter NOT_APPLICABLE for DB that doesn't have security applied\)
#     -- Param 9:  Record Limit \(Max number of records to export/import for each collection\)
#     -- Param 10: Directory path for export files
#     -- Param 11: What to do with Mongoexport files when done \(leave_dumpfiles or delete_dumpfiles\)
#     -- Param 12: What to do with logfiles when done \(leave_logs or delete_logs\)
#     -- Param 13: orgIds for filtering dmlesCatalog.offer records, comma delimited \(overrides record limit\)
#
#  * Param 13 is optional. If any of params 1-12 are not populated, script will abort
#
# Calling examples:
#   Standard example, sample of 100 records:
#     ./mongoExportAndImportWithLimit.sh replDMLES01/dmeddb3201:27017,dmeddb3202:27017,dmeddb3203:27017 dmlesSystem sourceDbUsername sourceDbPassword localhost:27017 dmlesSystem NOT_APPLICABLE NOT_APPLICABLE 1000 c:/workspace/databases/temp delete_dumpfiles delete_logs
#   
#   Example with orgIds filter for dmlesCatalog.offer:
#     ./mongoExportAndImportWithLimit.sh replDMLES01/dmeddb3201:27017,dmeddb3202:27017,dmeddb3203:27017 dmlesCatalog sourceDbUsername sourceDbPassword localhost:27017 dmlesCatalog NOT_APPLICABLE NOT_APPLICABLE 30000 c:/workspace/databases/temp delete_dumpfiles delete_logs W34GNC,FM3099
# ==========================================================================================================================

current_time=`date`
current_user=`whoami`

echo
echo
echo ===================================================================================================
echo mongoexportAndImportRecLimit.sh script initiated ${current_time} by user ${current_user}
echo

# =====================================================================
#  Clear out variable values  \(any junk left over from a previous run\)
# =====================================================================
unset filename
unset srcConnectionStr
unset srcDbName
unset srcDbUsername
unset srcDbPassword

unset tgtConnectionStr
unset tgtDbName
unset tgtDbUsername
unset tgtDbPassword

unset recordLimit
unset exportDirPath
unset finalExportFileDisp
unset finalLogFileDisp
unset orgIdFilterCommaDelimitedString
unset offerFilterQuery
unset filterCollectionByOrgs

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
unset collectionJsonFile
unset collectionLogFile
unset collectionLogFileRetry
unset collectionLogFileRetry2

unset mongoExportCommand
unset exportFilterScript

# =====================================================================
#  Set variable values based on params entered
# =====================================================================
filename=`basename "$0"`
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

recordLimit=$9
exportDirPath=${10}
finalExportFileDisp=${11}
finalLogFileDisp=${12}
orgIdFilterCommaDelimitedString=${13}

# =====================================================================
#  Error out if insufficient or invalid params and set other defaults
# =====================================================================
if [ "${exportDirPath}" == "" ] ; then
   echo Insuffienct parameters entered
   echo
   edit
fi

exportFilterScript=${exportDirPath}/offer_filter_export.sh

if [ "${finalExportFileDisp}" == "" ] ; then
   finalExportFileDisp=delete_dumpfiles
elif  [ "${finalExportFileDisp}" != "leave_dumpfiles" ] && [ "${finalExportFileDisp}" != "delete_dumpfiles" ] ; then
   finalExportFileDisp=delete_dumpfiles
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

# =====================================================================
#  Provide information to the user
# =====================================================================
echo ...Record limit........... ${recordLimit}

if [ "${orgIdFilterCommaDelimitedString}" == "" ]; then
   echo ...orgIds for offer........ NA
else
   echo ...orgIds for offer........ ${orgIdFilterCommaDelimitedString}
fi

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

echo ...finalExportFileDisp.... $finalExportFileDisp
echo ...finalLogFileDisp....... $finalLogFileDisp
echo ===================================================================================================

# =====================================================================
#  Connect to Source DB, write out Collection names to file
# =====================================================================
useDbCommand="use ${srcDbName}"
getCollNamesCommand="db.getCollectionNames().forEach(function(doc) {print(doc)});"
collectionNamesFile=${exportDirPath}/collectionNames_${srcDbName}.txt

echo
echo Writing collection names to file... ${collectionNamesFile}

mongo ${mongoSrcFullConnect} <<EOF > ${collectionNamesFile}
  ${useDbCommand}
  ${getCollNamesCommand} 
EOF

# ==============================================================================================
#  Loop thru collection names file line by line, filter out lines that are NOT collection names.  
#  Then perform export from source DB and import into target DB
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
     collectionJsonFile=${exportDirPath}/${collectionName}.json
     collectionLogFile=${exportDirPath}/${collectionName}.log
     collectionLogFileRetry=${exportDirPath}/${collectionName}_retry.log
     collectionLogFileRetry2=${exportDirPath}/${collectionName}_retry2.log

     echo
     echo =================================================
     echo ${srcDbName}.${collectionName}
     echo =================================================
     echo Exporting from Source DB...

     filterCollectionByOrgs=false

     if [ "${srcDbName}" == "dmlesCatalog" ] ; then
         if [ "${collectionName}" == "offer" ] ; then
            if [ "${orgIdFilterCommaDelimitedString}" != "" ] ; then
               filterCollectionByOrgs=true
            fi
         fi
     fi

     if [ "${filterCollectionByOrgs}" == "true" ] ; then
         IFS=',' read -r -a orgIdFilterArray <<< "${orgIdFilterCommaDelimitedString}"
         exportFilterPortion=""
         for element in "${orgIdFilterArray[@]}"; do   
            exportFilterPortion=${exportFilterPortion}\"${element}\"; 
            exportFilterPortion=${exportFilterPortion},;
         done
         exportFilterPortion=${exportFilterPortion::-1}
         exportFilterPortion="'{ \"organizationIdentifier\": { \"\$in\": [ ${exportFilterPortion} ] } }'"
     fi

     if [ "${filterCollectionByOrgs}" == "true" ] ; then
        echo Applying query filter as follows: ${exportFilterPortion}
        echo
        mongoExportCommand="mongoexport ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} -q=${exportFilterPortion} --out=${collectionJsonFile}"
        echo $mongoExportCommand > ${exportFilterScript}
        chmod 770 ${exportFilterScript}
        ${exportFilterScript} > ${collectionLogFile} 2>&1
     else
        mongoexport ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} --limit=${recordLimit} --out=${collectionJsonFile} > ${collectionLogFile} 2>&1
     fi

     if grep "findstr X509_STORE_add_cert" ${collectionLogFile}; then

        echo MongoExport ERROR may have occurred...SSL error...RETRYING...

        if [ "${filterCollectionByOrgs}" == "true" ] ; then
            echo Applying query filter as follows: ${exportFilterPortion}
            echo
            mongoExportCommand="mongoexport ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} -q=${exportFilterPortion} --out=${collectionJsonFile}"
            echo $mongoExportCommand > ${exportFilterScript}
            chmod 770 ${exportFilterScript}
            ${exportFilterScript} > ${collectionLogFileRetry} 2>&1
        else
             mongoexport ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} --limit ${recordLimit} --out ${collectionJsonFile} > ${collectionLogFileRetry} 2>&1
        fi

        if grep "findstr X509_STORE_add_cert" ${collectionLogFileRetry}; then

             echo MongoExport ERROR may have occurred on RETRY...SSL error...RETRYING AGAIN...

             if [ "${filterCollectionByOrgs}" == "true" ] ; then
                echo Applying query filter as follows: ${exportFilterPortion}
                echo
                mongoExportCommand="mongoexport ${mongoSrcFullConnect} -d=${srcDbName} -c=${collectionName} -q=${exportFilterPortion} --out=${collectionJsonFile}"
                echo $mongoExportCommand > ${exportFilterScript}
                chmod 770 ${exportFilterScript}
                ${exportFilterScript} > ${collectionLogFileRetry2} 2>&1
             else
                  mongoexport ${mongoSrcFullConnect} --db ${srcDbName} -c ${collectionName} --limit ${recordLimit} --out ${collectionJsonFile} > ${collectionLogFileRetry2} 2>&1
             fi

             if grep "findstr X509_STORE_add_cert" ${collectionLogFileRetry2}; then

                  echo MongoExport ERROR may have occurred on SECOND RETRY...SSL error...UNSUCCESSFUL
             else
                  echo MongoExport SECOND RETRY appears to have been SUCCESSFUL
             fi
        else
             echo MongoExport RETRY appears to have been successful
        fi
     else
        echo MongoExport appears to have been SUCCESSFUL
     fi

     echo
     echo Importing into Target DB...
     echo

     mongoimport ${mongoTgtFullConnect} -d=${tgtDbName} -c=${collectionName} --drop ${collectionJsonFile}
  fi
done < "${collectionNamesFile}"

# =====================================================================
# Delete offer filter export script if it exists
# =====================================================================
if ls ${exportFilterScript} 1> /dev/null 2>&1; then
   rm -f ${exportFilterScript};
fi

# =====================================================================
# Delete export files if requested by caller
# =====================================================================
if [ "${finalExportFileDisp}" == "delete_dumpfiles" ] ; then
    if ls ${exportDirPath}/*.json 1> /dev/null 2>&1; then
       rm ${exportDirPath}/*.json;
    fi
fi

# =====================================================================
# Delete collection names file and log files if requested by caller
# =====================================================================
if [ "${finalLogFileDisp}" == "delete_logs" ] ; then
   if ls ${collectionNamesFile} 1> /dev/null 2>&1; then
      rm ${collectionNamesFile};
   fi
   if ls ${exportDirPath}/*.log 1> /dev/null 2>&1; then
      rm ${exportDirPath}/*.log 
   fi
fi

# =====================================================================
#  Finished!  Rock n Roll!
# =====================================================================
