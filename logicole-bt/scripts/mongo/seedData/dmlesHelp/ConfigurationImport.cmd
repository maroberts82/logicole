echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

rem mongoimport --db dmlesHelp --collection Configuration --file %xdriveDir%\dmlesHelp\Configuration.json --host localhost --port 27017 --drop
mongoimport --db dmlesHelp --collection Configuration --file dmlesHelp\Configuration.json --host localhost --port 27017 --drop
