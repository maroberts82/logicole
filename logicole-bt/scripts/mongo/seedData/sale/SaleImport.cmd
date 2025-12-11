:: mongoimport --db sale --collection CallNumRange --file sale\CallNumRange.json --host localhost --port 27017 --drop
:: mongoimport --db sale --collection CustomerContract --file sale\CustomerContract.json --host localhost --port 27017 --drop
:: mongoimport --db sale --collection seller --file sale\seller.json --host localhost --port 27017 --drop
:: mongoimport --db sale --collection SellerType --file sale\SellerType.json --host localhost --port 27017 --drop
:: mongoimport --db sale --collection buyerSellerAccount --file sale\buyerSellerAccount.json --host localhost --port 27017 --drop
mongoimport --db sale --collection sellerTypeOrderConfiguration --file sale\sellerTypeOrderConfiguration.json --host localhost --port 27017 --drop
:: mongoimport --db sale --collection SellerCallNumber --file sale\SellerCallNumber.json --host localhost --port 27017 --drop
