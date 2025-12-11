:: MongoDB Replica Set With 3 Nodes NOTES
::
::  Oplog lives in "local" database, "oplog.rs" collection.  In Robo3T, System-->local->Collections-->oplog.rs
::  Oplog can grow up to 990 MB.  Cannot be set lower.
::     Check size:  in Robo3T, right click collection and choose "Statistics"
::                  command line,  db.getCollection('oplog.rs').stats()
::     Refresh C:\workspace\databases\mongodb-2-0\Data periodically as needed to shrink down
::     Delete contents of c:\workspace\databases\mongodb-2-0\data_replset_node2 when not needed for replset ops
::     Delete contents of c:\workspace\databases\mongodb-2-0\data_replset_node3 when not needed for replset ops
::
::  If secondary data directories do not yet exist, script will create them...takes a couple min to replicate data
::
::  If you are doing this for the first time, recommend deleting or clearing out the secondary directories if you have them
:: 
::  KEY NOTES: 
::   * Adjust Robo3T as needed to connect to 3-member replica set...for best results, use the latest Robo3T version 1.4 as of Feb 2022
:: 
::   * Adjust local Wildfly as follows:  
::            Edit this file:  C:\workspace\servers\lc-wildfly\modules\conf\main\properties\config.properties
::               Change "dmles.mongo.hosts=localhost:27017"  TO  "dmles.mongo.hosts=rs/localhost:27017,localhost:27018,localhost:27019"
::
::            Do not forget to change it back to normal when you are done with replica set work
::
::   * BT/PT launch sequence:
::      -- Start MongoDB........ THIS script
::      -- Start Wildfly........ wildfly-clean-start.cmd
::      -- Deploy LogiCole BT... scripts\deployAll.cmd
::      -- Start Nginx.......... nginx-start.cmd
::      -- Deploy the PT
::
set primaryDataDirectory=c:\workspace\databases\mongodb-2-0\Data
set secondaryDataDirectory2=c:\workspace\databases\mongodb-2-0\data_replset_node2
set secondaryDataDirectory3=c:\workspace\databases\mongodb-2-0\data_replset_node3
::
if exist "%secondaryDataDirectory2%" rmdir %secondaryDataDirectory2%
mkdir %secondaryDataDirectory2%
::
if exist "%secondaryDataDirectory3%" rmdir %secondaryDataDirectory3%
mkdir %secondaryDataDirectory3%
::
::
start "MongoDB" cmd /c mongod.exe --port 27017 --dbpath %primaryDataDirectory% --bind_ip localhost  --replSet "rs"
::
TIMEOUT /T 2
start "MongoDB Secondary Node 2" cmd /c mongod.exe --port 27018 --dbpath %secondaryDataDirectory2% --bind_ip localhost --replSet "rs"
::
TIMEOUT /T 2
start "MongoDB Secondary Node 3" cmd /c mongod.exe --port 27019 --dbpath %secondaryDataDirectory3% --bind_ip localhost --replSet "rs"
::
TIMEOUT /T 2
start "Mongo Client" cmd /c mongo.exe --host localhost:27017 --eval 'rs.add("localhost:27018")'
::
TIMEOUT /T 2
start "Mongo Client" cmd /c mongo.exe --host localhost:27017 --eval 'rs.add("localhost:27019")'
::
TIMEOUT /T 2
:: Initiate and configure the replica set, making 27017 node the primary
mongo --host localhost:27017 < mongo_3node_replset_initiate.js

