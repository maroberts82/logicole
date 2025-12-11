use dmlesInventory

print("================================")
print( "collection: InventoryRecord")
print("================================")

db.InventoryRecord.dropIndex("InventoryRecord_invOwnerRefId_entProdId_idxU")

db.InventoryRecord.createIndex(
  { "inventoryOwnerRef.id" : 1,
    "enterpriseProductIdentifier" : 1
  },
  {
    name: "InventoryRecord_invOwnerRefId_entProdId_idxU",
    unique: true,
    background : true
  }
)


print("================================")
print( "collection: Excess")
print("================================")

db.InventoryRecord.dropIndex("Excess_idxTxt")

db.Excess.createIndex(
  { reportingService: "text", 
    itemId: "text", 
    itemDescription: "text", 
    unitOfSale: "text"
  },
  {
    name: "Excess_idxTxt",
    background: true
  }
)


print("================================")
print( "collection: InventoryOwner")
print("================================")

db.InventoryOwner.dropIndex("InventoryOwner_currentNodeRefId_idxU")

db.InventoryOwner.createIndex(
  { "currentNodeRef.id": 1
  },
  {
    name: "InventoryOwner_currentNodeRefId_idxU",
    unique: true,
    background: true
  }
)


print("===================================")
print( "collection: Stratification")
print("===================================")

db.Stratification.dropIndex("Stratification_name_idxU")

db.Stratification.createIndex(
  { "name": 1
  },
  {
    "name": "Stratification_name_idxU",
    unique: true,
    background: true
  }
)




//print("================================")
//print( "collection: (collection name)")
//print("================================")
