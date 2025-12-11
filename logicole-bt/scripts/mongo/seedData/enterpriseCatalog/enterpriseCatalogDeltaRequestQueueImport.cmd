echo off
mongoimport --db enterpriseCatalog --collection deltaRequestQueue --file enterpriseCatalog\deltaRequestQueue.json --host localhost --port 27017 --drop
