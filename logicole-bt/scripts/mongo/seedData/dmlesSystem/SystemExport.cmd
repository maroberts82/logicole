echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

rem mongoexport --db dmlesSystem --collection AuthoritativeSource --sort "{code: 1}" --out %xdriveDir%\dmlesSystem\AuthoritativeSource.json
rem mongoexport --db dmlesSystem --collection Frequency --sort "{name: 1}" --out %xdriveDir%\dmlesSystem\Frequency.json
rem mongoexport --db dmlesSystem --collection Configuration --sort "{property: 1}" --out %xdriveDir%\dmlesSystem\Configuration.json
rem mongoexport --db dmlesSystem --collection Tag --sort "{name: 1}" --out %xdriveDir%\dmlesSystem\Tag.json
rem mongoexport --db dmlesSystem --collection CustomizableType --sort "{displayName: 1}" --out %xdriveDir%\dmlesSystem\CustomizableType.json

mongoexport --db dmlesSystem --collection AuthoritativeSource --sort "{name: 1}" --out dmlesSystem\AuthoritativeSource.json
mongoexport --db dmlesSystem --collection Frequency --sort "{name: 1}" --out dmlesSystem\Frequency.json
mongoexport --db dmlesSystem --collection Configuration --sort "{property: 1}" --out dmlesSystem\Configuration.json
mongoexport --db dmlesSystem --collection Tag --sort "{name: 1}" --out dmlesSystem\Tag.json
mongoexport --db dmlesSystem --collection CustomizableType --sort "{displayName: 1}" --out dmlesSystem\CustomizableType.json
mongoexport --db dmlesSystem --collection FeatureFlag --sort "{name: 1}" --out dmlesSystem\FeatureFlag.json


