=============================================================================================
indexes directory
=============================================================================================

Put your LogiCole MongoDB index-creation scripts in here (1 .js per microservice DB).

The scripts in the "pre1.9.0_legacy_index_scripts directory" are for the pre-1.9.0 LogiCole.
All the indexes in these old scripts SHOULD BE included in the "createIndexes" scripts here.
The old scripts are just being kept for reference purposes, and should be eliminated at some point
after LogiCole 1.9.0 has deployed to production.

The scripts that have "future_" at the beginning of the filename are for databases that are not yet slated
for release, but for which work has been done.  When it is time to work on these again, remove
the "future_" from the file names, and these scripts  and will be run by the local seed scripts, 
just like the others.

NOTE---coordinate with DB Engineers and provide them copies of these scripts, so they can keep their 
       own scripts (which they run on the DB servers) up to speed.

NOTE---the databaseX_createIndexes.cmd script used by the developers requires the naming convention 
       being used here (createIndexes_databaseName.js)
