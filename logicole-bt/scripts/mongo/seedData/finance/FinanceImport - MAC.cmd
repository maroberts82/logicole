echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"

mongoimport --db finance --collection MainAccountCode --mode upsert --file %xdriveDir%\finance\MainAccountCode.json
