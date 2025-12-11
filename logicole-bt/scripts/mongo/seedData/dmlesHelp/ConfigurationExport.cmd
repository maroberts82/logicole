echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

rem mongoexport --db dmlesHelp --collection Configuration --sort "{property: 1}" --out %xdriveDir%\dmlesHelp\Configuration.json
mongoexport --db dmlesHelp --collection Configuration --sort "{name: 1}" --out dmlesHelp\Configuration.json
