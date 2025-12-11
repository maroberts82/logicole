use dmlesReceipt 

print("================================")
print( "collection: Due In")
print("================================")

// db.DueIn.dropIndex("searchTextIndex")
db.DueIn.createIndex(
   {
      "documentNumber": "text",
	  "createdBy": "text",
	  "sellerRef.name": "text",
	  "buyerRef.name": "text",
      "offer.organizationIdentifier": "text",
      "offer.enterpriseItemIdentifier": "text",
      "offer.sellerProductIdentifier": "text",
      "offer.enterpriseProductIdentifier": "text",
      "offer.defaultSource": "text",
      "offer.product.ndc": "text",
      "offer.product.shortItemDescription": "text",
      "offer.product.longItemDescription": "text",
      "offer.product.manufacturer": "text",
      "offer.product.commodityType": "text",
      "offer.product.unspscCommodity": "text",
	},
   {
     weights: {
     "documentNumber": 10,
	  "createdBy": 10,
	  "sellerRef.name": 10,
	  "buyerRef.name": 10,
      "offer.organizationIdentifier": 10,
      "offer.enterpriseItemIdentifier": 10,
      "offer.sellerProductIdentifier": 10,
      "offer.enterpriseProductIdentifier": 10,
      "offer.defaultSource": 7,
      "offer.product.ndc": 6,
      "offer.product.shortItemDescription": 6,
      "offer.product.longItemDescription": 6,
      "offer.product.manufacturer": 5,
      "offer.product.commodityType": 5,
      "offer.product.unspscCommodity": 5,
     },
     name: "searchTextIndex",
   }
)