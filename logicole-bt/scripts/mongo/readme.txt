================================================================================
readme for logicole-bt\scripts\mongo
================================================================================
Updated June 2020


-----------------------------------------------
Breakout of the key scripts in this directory:
-----------------------------------------------
* mongoLocalSeed.sh
    -- Runs local seed by copying from Dev environment to localhost database.
    -- It also builds all the indexes via scripts contained herein.  (See indexes subdirectory).
    -- Use this script to get your localhost environment up-to-speed with Dev.
    -- Optional parameters can be used to limit the # of records (good for faster performance) and to run for a single database
       and/or to limit the dmlesCatalog.offer collection to certain set of org identifiers.
         ---- See script header comments---Especially, see the "Calling examples" section in the script's comments!!!

    -- NOTE: data will get written, temporarily, to C:/workspace/databases/temp directory
         ---- Script will try to create this directory if it is not already in place

* mongoLocalSeed.cmd
    -- Calls GitBash and runs mongoLocalSeed.sh
    -- The purpose of this script is to provide the user with a simple, double-clickable way to run mongoLocalSeed.sh

* mongoLocalSeedMinSet.sh
    -- GitBash script that has replaced the former .cmd version of the sript.
    -- Makes calls to mongoLocalSeed.sh, passing in only the databases that are part of the "min set": dmlesUser and dmlesOrganization
         ---- It is quite easy to edit the script to add other databases, as needed.

* mongoLocalSeedMinSet.cmd
    -- Calls GitBash and runs mongoLocalSeedMinSet.sh
    -- The purpose of this script is to provide the user with a simple, double-clickable way to run mongoLocalSeedMinSet.sh
 
* mongoImportJsonData.cmd
    -- Still a .cmd script!  You can run via double-click, no need for GitBash.
    -- Runs local seed by doing monogimport of JSON files stored in the seedData directory.
    -- It also builds all the indexes via scripts contained herein.  (See indexes subdirectory).
    -- Developers can use this as a way to seed their latest-and-greatest JSON data that has not yet made it into the main Dev branch and the Dev DB server environment.

* mongoDumpAndRestore.sh
    -- "Child script" called by mongoLocalSeed.sh
    -- Can be called on its own, but huge number of params (examples included in script header comments)

* mongoExportAndImportWithLimit.sh
    -- "Child script" called by mongoLocalSeed.sh
    -- Can be called on its own, but huge number of params (examples included in script header comments)

* mongoUserProfiles.cmd
    -- Runs script for creating a single user profile or multi-user profiles to localhost database.
    -- The Single Insert User Profile script uses an JSON file (ProfileTemplate.json) as a template to create a new account in the Mongo AppUserProfile collection.
       Use the command prompt to enter in First Name, Last Name, Email and PKI information.
    -- The Multi-Insert User Profiles script uses an JSON file (MyProfiles.json) to read and create new accounts or update existing accounts in the AppUserProfile collection.
       ---- Replace the sample profiles data located at C:\workspace\MyProfiles.json with your own profiles before running Multi-Insert User Profiles script.


-----------------------------------------------
Other directories:
-----------------------------------------------
* seedData
    -- Contains the JSON seed data 
    -- Keep this data up-to-date!!  DB Engineers will use this data to load the Dev DB server environment (as of May 2019)

* indexes
    -- Contain index-creation scripts
    -- Keep these up-to-date!  Add as we go, as new indexes are needed.
    -- See readme.txt within this directory

* json.schema
    -- Contains JSON schema info for buyer, seller, offer, product and other data.

* updateData
    -- Holding place for data to be used in updates. (Not used in the key scripts described above)

* indexes/pre1.9.0_legacy_index_scripts
    -- Old scripts used for LogiCole 1.8.X and earlier releases
    -- Indexes in these scripts are included within the scripts in the indexes directory
    -- These old scripts are just kept for reference, and can eventually be deleted

* old
    -- Holding place for MongoDB-related scripts that are obsolete or no longer used, but good to have around for reference

* old/1.x_seedAndConvertRbac
    -- Scripts to seed your localhost 2.x environment by pulling from the LogiCole Dev (1.x) environment
    -- Scripts that handle coversion of endpoint and roll-based-access data from the 1.x to the 2.x format

* old/convertNodeToOrganization
    -- Scripts that were used for converting the Node collection to the Organization collection
