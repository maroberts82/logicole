:: mongoexport --db order --collection Buyer --sort "{_id: 1}" --out order\Buyer.json
:: mongoexport --db order --collection Configuration --sort "{_id: 1}" --out order\Configuration.json
:: mongoexport --db order --collection BuyerCart --sort "{_id: 1}" --out order\BuyerCart.json
:: mongoexport --db order --collection BuyerCart_BuyerLevel --sort "{_id: 1}" --out order\BuyerCart_BuyerLevel.json
:: mongoexport --db order --collection Order --sort "{_id: 1}" --out order\Order.json
:: mongoexport --db order --collection OrderItem --sort "{_id: 1}" --out order\OrderItem.json
:: mongoexport --db order --collection OrderInformation --sort "{_id: 1}" --out order\OrderInformation.json
:: mongoexport --db order --collection Cart --sort "{_id: 1}" --out order\Cart.json
:: mongoexport --db order --collection ExternalOrderConfiguration --sort "{_id: 1}" --out order\ExternalOrderConfiguration.json
:: mongoexport --db order --collection InternalReferenceIdConfig --sort "{_id: 1}" --out order\InternalReferenceIdConfig.json
:: mongoexport --db order --collection AdviceCode --sort "{_id: 1}" --out order\AdviceCode.json
:: mongoexport --db order --collection DemandCode --sort "{_id: 1}" --out order\DemandCode.json
:: mongoexport --db order --collection SignalCode --sort "{_id: 1}" --out order\SignalCode.json
:: mongoexport --db order --collection MediaStatus --sort "{_id: 1}" --out order\MediaStatus.json
:: mongoexport --db order --collection Priority --sort "{_id: 1}" --out order\Priority.json
 mongoexport --db order --collection DistributionCode --sort "{_id: 1}" --out order\DistributionCode.json
