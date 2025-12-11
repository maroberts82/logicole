use dmlesCatalog


print("=============================================================")
print( "collection: commodityClass")
print("=============================================================")

db.commodityClass.dropIndex("commodityClassName")

db.commodityClass.createIndex(
  { "commodityClassName" : 1 },
  { 
    name: "commodityClassName",
    background: true 
  }
)



print("=============================================================")
print( "collection: siteCatalog")
print("=============================================================")

db.siteCatalog.dropIndex("ndc")

db.siteCatalog.createIndex(
  {  "ndc" : 1
  },
  { 
    name: "ndc",
    background: true 
  }
)


db.siteCatalog.dropIndex("siteDodaac_itemId")

db.siteCatalog.createIndex(
  {  "siteDodaac" : 1,
     "itemId" : 1  
  },
  { 
    name: "siteDodaac_itemId",
    background: true 
  }
)


db.siteCatalog.dropIndex("siteDodaac_itemSerial" )

db.siteCatalog.createIndex(
  {  
    "siteDodaac" : 1,
    "itemSerial" : 1    
  },
  { 
    name: "siteDodaac_itemSerial",
    background: true
  }
)


db.siteCatalog.dropIndex("siteDodaac_commType_itemId")

db.siteCatalog.createIndex(
  {  
      "siteDodaac" : 1,
      "commType" : 1,
      "itemId" : 1
  },
  {
    name: "siteDodaac_commType_itemId",
    background: true
  }
)


db.siteCatalog.dropIndex("productSeqId")

db.siteCatalog.createIndex(
  {  
      "productSeqId" : 1
  },
  {
    name: "productSeqId",
    background: true
  }
)


db.siteCatalog.dropIndex("enterpriseItemIdentifier")

db.siteCatalog.createIndex(
  {  
     "enterpriseItemIdentifier" : 1 
  },
  {
    name: "enterpriseItemIdentifier",
    background: true
  }
)


db.siteCatalog.dropIndex("sources.sosSerial")

db.siteCatalog.createIndex(
  {  
     "sources.sosSerial" : 1 
  },
  {
    name: "sources.sosSerial",
    background: true
  }
)


db.siteCatalog.dropIndex( "weightedTextIndex" )

db.siteCatalog.createIndex(
  {
    "siteDodaac" : 1,
    "_fts" : "text",
    "_ftsx" : 1
  },
  {
    weights : {
      "commodityClsNm" : 5,
      "deviceCd" : 2,
      "deviceClassCode" : 2,
      "deviceClassText" : 2,
      "deviceText" : 3,
      "enterpriseItemIdentifier" : 10,
      "federalSupplyClass" : 2,
      "itemId" : 10,
      "locField1" : 1,
      "longItemDesc" : 8,
      "manufCatNum" : 10,
      "manufacturerNm" : 8,
      "ndc" : 10,
      "nsn" : 10,
      "shortItemDesc" : 8,
      "sources.dapaNum" : 8,
      "sources.packaging.ecatItemId" : 8,
      "sources.packaging.ipGtin" : 10,
      "sources.packaging.nsn" : 10,
      "sources.sosCd" : 5,
      "sources.supplierNm" : 8,
      "sources.vendItemNum" : 10
    },
    name: "weightedTextIndex",
    background: true 
  }
)


db.siteCatalog.dropIndex("enterpriseProductIdentifier")

db.siteCatalog.createIndex(
  {  
     "enterpriseProductIdentifier" : 1   
  },
  {
    name: "enterpriseProductIdentifier",
    background: true
  }
)



db.siteCatalog.dropIndex("siteDodaac_itemId")

db.siteCatalog.createIndex(
  {
    "siteDodaac" : 1,
    "itemId" : 1
  },
  {
    name: "siteDodaac_itemId",
    background: true
  }
)



db.siteCatalog.dropIndex("commodityClsNm_pocsItemInd")

db.siteCatalog.createIndex(
  { "commodityClsNm" : 1, 
    "pocsItemInd" : 1 
  },
  {
    name: "commodityClsNm_pocsItemInd",
    background: true
  }
);
