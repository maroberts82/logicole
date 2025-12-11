echo off
mongoexport --db enterpriseCatalog --collection deltaRequestQueue --out enterpriseCatalog\deltaRequestQueue.json
