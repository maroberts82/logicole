echo off
mongoimport --db catalog --collection Configuration --file catalog\Configuration.json --drop --maintainInsertionOrder
