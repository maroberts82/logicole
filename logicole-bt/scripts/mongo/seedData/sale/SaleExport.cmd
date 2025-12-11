:: mongoexport --db sale --collection seller --sort "{sellerName: 1}" --out sale\seller.json
:: mongoexport --db sale --collection SellerType --sort "{sellerType: 1}" --out sale\SellerType.json
:: mongoexport --db sale --collection CustomerContract --sort "{contractNum: 1}" --out sale\CustomerContract.json
:: mongoexport --db sale --collection buyerSellerAccount --sort "{buyerId: 1}" --out sale\buyerSellerAccount.json
mongoexport --db sale --collection sellerTypeOrderConfiguration --sort "{_id: 1}" --out sale\sellerTypeOrderConfiguration.json
:: mongoexport --db sale --collection SellerCallNumber --sort "{_id: 1}" --out sale\SellerCallNumber.json