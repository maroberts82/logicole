mongoimport --db receipt --collection DueIn --file receipt\Duein.json --host localhost --port 27017 --drop
mongoimport --db receipt --collection Configuration --file receipt\Configuration.json --host localhost --port 27017 --drop


call receiptCreateIndexes.cmd