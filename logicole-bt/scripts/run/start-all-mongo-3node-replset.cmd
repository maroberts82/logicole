TITLE Start All, with MongoDB 3-node replica set
::
:: Before running, adjust local Wildfly as follows:  
::    Edit this file:  C:\workspace\servers\lc-wildfly\modules\conf\main\properties\config.properties
::           Change "dmles.mongo.hosts=localhost:27017"  TO  "dmles.mongo.hosts=rs/localhost:27017,localhost:27018,localhost:27019"
::
::    Do not forget to change it back to normal when you are done with replica set work
::
:: MongoDB Replica Set NOTES
::    Oplog lives in "local" database, "oplog.rs" collection.  In Robo3T, System-->local->Collections-->oplog.rs
::    Oplog can grow up to 990 MB.  Cannot be set lower.
::       Check size:  in Robo3T, right click collection and choose "Statistics"
::                    command line,  db.getCollection('oplog.rs').stats()
::       Refresh C:\workspace\databases\mongodb-2-0\Data periodically as needed to shrink down


set leave=%1
call nginx-stop.cmd
TIMEOUT /T 2
call nginx-start.cmd
call mongo_3node_replset_start.cmd
start cmd /k wildfly-clean-start.cmd
TIMEOUT /T 2
cd ../deploy
start cmd /k deployAll.cmd

if NOT DEFINED leave exit
cd ..