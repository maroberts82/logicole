use receipt

print("================================")
print( "collection: DueIn")
print("================================")

db.DueIn.dropIndex("DueIn_buyerId_sellerId_idx");

db.DueIn.createIndex(
  {"buyerRef.id": 1.0,
   "sellerRef.id": 1.0
  },
  {name: "DueIn_buyerId_sellerId_idx", 
   background: true
  } 
);

db.DueIn.dropIndex("dueInFacets")
db.DueIn.createIndex({
	"documentNumber" : 1.0,
	"buyerRef.name" : 1.0,
	"sellerRef.name" : 1.0,
	"createdBy" : 1.0,
	"customerItemSourcing.catalogItemIdentifier" : 1.0,
	"customerItemSourcing.enterpriseProductIdentifier" : 1.0,
	"customerItemSourcing.itemSourcingRef.itemRef.shortItemDescription" : 1.0,
	"customerItemSourcing.packageUnitDescription" : 1.0
}, 
{
	"name" : "dueInFacets",
	background : true
})


