echo off

mongoexport --db dmlesFilemanager --collection Configuration --sort "{name: 1}" --pretty --out dmlesFilemanager\Configuration.json

mongoexport --db dmlesFilemanager --collection FileManagerConfig --sort "{property: 1}" --pretty --out dmlesFilemanager\FileManagerConfig.json

mongoexport --db dmlesFilemanager --collection FileSequence --pretty --out dmlesFilemanager\FileSequence.json

::mongoexport --db dmlesFilemanager --collection FileManager --sort "{name: 1}" --pretty --out dmlesFilemanager\FileManager.json
