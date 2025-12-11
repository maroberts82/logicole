use catalog

print("================================")
print( "collection: Catalog")
print("================================")

db.Catalog.dropIndexes()
db.Catalog.createIndex({"catalogItemIdentifier": 1}, {"name": "catalogItemIdentifier", background: true})
db.Catalog.createIndex({"enterpriseProductIdentifier": 1}, {"name": "enterpriseProductIdentifier", background: true})
db.Catalog.createIndex({"buyerRef.name": 1}, {"name": "buyerName", background: true})
db.Catalog.createIndex({"sellerRef.sellerName": 1}, {"name": "sellerName", background: true})
db.Catalog.createIndex({"sellerRef.id": 1, "buyerRef.id":1 }, {"name": "buyerSellerIds", background: true})
db.Catalog.createIndex(
   {
      "catalogItemIdentifier": "text",
      "itemRef.enterpriseProductIdentifier": "text",
	  "itemRef.manufacturer": "text",
      "itemRef.manufacturerCatalogNumber": "text",
      "itemRef.ndc": "text",
      "itemRef.productNoun": "text",
	  "itemRef.productType":"text",
      "longDescription": "text",
	  "sellerRef.sellerName": "text",
      "shortDescription": "text"
  	},
   {
     weights: {
      "catalogItemIdentifier" : 10,
      "itemRef.enterpriseProductIdentifier" : 10,
      "itemRef.manufacturer" : 7,
      "itemRef.manufacturerCatalogNumber" : 10,
      "itemRef.ndc" : 10,
      "itemRef.productNoun" : 5,
      "itemRef.productType" : 5,
      "longDescription" : 8,
      "sellerRef.sellerName" : 4,
      "shortDescription" : 8
     },
     name: "weightedTextIndex",
     background: true
   }
)

print("================================")
print( "collection: EnterpriseSourcing")
print("================================")

db.EnterpriseSourcing.dropIndexes()
db.EnterpriseSourcing.createIndex({"enterpriseSourcingIdentifier": 1}, {"name": "enterpriseSourcingIdentifier", background: true})
db.EnterpriseSourcing.createIndex({"enterpriseProductIdentifier": 1}, {"name": "enterpriseProductIdentifier", background: true})
db.EnterpriseSourcing.createIndex(
   {
      "enterpriseSourcingIdentifier": "text",
      "enterpriseProductIdentifier": "text",
      "itemRef.longItemDescription": "text",
      "itemRef.manufacturer": "text",
      "itemRef.manufacturerCatalogNumber": "text",
      "itemRef.shortItemDescription": "text",
      "sellerProductIdentifier": "text",
      "sellerRef.sellerName": "text"
	},
   {
     weights: {
      "enterpriseSourcingIdentifier": 10,
      "enterpriseProductIdentifier": 10,
	  "itemRef.shortItemDescription": 8,
      "itemRef.longItemDescription": 8,
      "itemRef.manufacturer":8,
      "itemRef.manufacturerCatalogNumber": 9,
      "sellerRef.sellerName": 7,
      "sellerProductIdentifier": 10
     },
     name: "weightedTextIndex",
     background: true
   }
)
