:: mongoimport --db order --collection Buyer --mode upsert --file order\Buyer.json
mongoimport --db order --collection Configuration --mode upsert --file order\Configuration.json
:: mongoimport --db order --collection OrderInformation --mode upsert --file order\OrderInformation.json
:: mongoimport --db order --collection OrderItem --mode upsert --file order\OrderItem.json
:: mongoimport --db order --collection InternalReferenceIdConfig --mode upsert --file order\InternalReferenceIdConfig.json
:: mongoimport --db order --collection Cart --mode upsert --file order\Cart.json
:: mongoimport --db order --collection ExternalOrderConfiguration --mode upsert --file order\ExternalOrderConfiguration.json
:: mongoimport --db order --collection InternalReferenceIdConfig --mode upsert --file order\InternalReferenceIdConfig.json
:: mongoimport --db order --collection AdviceCode --mode upsert --file order\AdviceCode.json
:: mongoimport --db order --collection DemandCode --mode upsert --file order\DemandCode.json
:: mongoimport --db order --collection SignalCode --mode upsert --file order\SignalCode.json
:: mongoimport --db order --collection MediaStatus --mode upsert --file order\MediaStatus.json
:: mongoimport --db order --collection Priority --mode upsert --file order\Priority.json


