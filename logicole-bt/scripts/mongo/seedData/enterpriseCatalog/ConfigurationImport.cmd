echo off
mongoimport --db enterpriseCatalog --collection Configuration --file enterpriseCatalog\Configuration.json --drop --maintainInsertionOrder
