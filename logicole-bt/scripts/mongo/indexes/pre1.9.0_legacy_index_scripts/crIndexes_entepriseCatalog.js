use enterpriseCatalog


print("=============================================================")
print("collection: abiCatalog")
print("=============================================================")

db.abiCatalog.dropIndex("catalogSource_1_siteCount_1")

db.abiCatalog.createIndex(
  {
    "catalogSource" : 1,
    "siteCount" : 1
  },
  { 
    name: "catalogSource_1_siteCount_1",
    background: true
  }
)

db.abiCatalog.dropIndex("enterpriseProductIdentifier")

db.abiCatalog.createIndex(
  {
    "enterpriseProductIdentifier" : 1
  },
  { 
    name: "enterpriseProductIdentifier",
    background: true
  }
)



print("=============================================================")
print("collection: abiCatalogStaging")
print("=============================================================")

db.abiCatalogStaging.dropIndex("siteCount_inUseIndicator")

db.abiCatalogStaging.createIndex(
  {
    "siteCount" : 1,
    "inUseIndicator": 1
  },
  { 
    name: "siteCount_inUseIndicator",
    background: true
  }
)




db.abiCatalogStaging.dropIndex("equipment_sort")

db.abiCatalogStaging.createIndex(
  {
    "deviceCode" : 1,
    "equipmentManufacturer" : 1,
    "nameplateModel" : 1,
    "commonModel" : 1
  },
  { 
    name: "equipment_sort",
    background: true
  }
)


db.abiCatalogStaging.dropIndex("commodityType")

db.abiCatalogStaging.createIndex(
  {
    "commodityType" : 1
  },
  { 
    name: "commodityType",
    background: true
  }
)


db.abiCatalogStaging.dropIndex("enterpriseProductIdentifier")

db.abiCatalogStaging.createIndex(
  {
    "enterpriseProductIdentifier" : 1
  },
  {
    name: "enterpriseProductIdentifier",
    background: true
  }
)


db.abiCatalogStaging.dropIndex("mmcProductIdentifier")

db.abiCatalogStaging.createIndex(
  {
    "mmcProductIdentifier": 1
  },
  {
    name: "mmcProductIdentifier",
    background: true
  }
)


db.abiCatalogStaging.dropIndex("inUseIndicator")

db.abiCatalogStaging.createIndex(
  {
    "inUseIndicator": 1
  },
  {
    name: "inUseIndicator",
    background: true
  }
)


db.abiCatalogStaging.dropIndex("mergedTo")

db.abiCatalogStaging.createIndex(
  {
    "mergedTo": 1
  },
  { 
    name: "mergedTo",
    background: true
  }
)


db.abiCatalogStaging.dropIndex("catalogSource")

db.abiCatalogStaging.createIndex(
  {
    "catalogSource": 1
  },
  { 
    name: "catalogSource",
    background: true
  }
)


db.abiCatalogStaging.dropIndex("ndc")

db.abiCatalogStaging.createIndex(
  {
    "ndc": 1
  },
  { 
    name: "ndc",
    background: true
  }
)



print("=============================================================")
print("collection: commodityClass")
print("=============================================================")

db.commodityClass.dropIndex("commodityClassName")

db.commodityClass.createIndex(
  {
     "commodityClassName" : 1
  },
  {
    name: "commodityClassName",
    background: true
  }
)



print("=============================================================")
print("collection: commodityType")
print("=============================================================")

db.commodityType.dropIndex("unspscClass")

db.commodityType.createIndex(
  {
     "unspscClass" : 1
  },
  {
    name: "unspscClass",
    background: true
  }
)



print("=============================================================")
print("collection: genericIdUnspscMap")
print("=============================================================")

db.genericIdUnspscMap.dropIndex("genericId")

db.genericIdUnspscMap.createIndex(
  {
     "genericId" : 1
  },
  {
    name: "genericId",
    background: true
  }
)




print("=============================================================")
print("collection: gtinPackaging")
print("=============================================================")

db.gtinPackaging.dropIndex("gtin1")

db.gtinPackaging.createIndex(
  {
     "gtin1" : 1
  },
  {
    name: "gtin1",
    background: true
  }
)


db.gtinPackaging.dropIndex("mmcProductIdentifier")

db.gtinPackaging.createIndex(
  {
     "mmcProductIdentifier" : 1
  },
  {
    name: "mmcProductIdentifier",
    background: true
  }
)


print("=============================================================")
print("collection: hcpcsImplant")
print("=============================================================")

db.hcpcsImplant.dropIndex("hcpcsCode")

db.hcpcsImplant.createIndex(
  {
     "hcpcsCode" : 1
  },
  {
    name: "hcpcsCode",
    background: true
  }
)



print("=============================================================")
print("collection: mmcNsnMap")
print("=============================================================")

db.mmcNsnMap.dropIndex("mmcProductIdentifier_packageQuantity")

db.mmcNsnMap.createIndex(
  {
    "mmcProductIdentifier" : 1,
    "packageQuantity" : 1
  },
  {
    name: "mmcProductIdentifier_packageQuantity",
    background: true
  }
)



print("=============================================================")
print("collection: mmcPackaging")
print("=============================================================")

db.mmcPackaging.dropIndex("mmcProductIdentifier")

db.mmcPackaging.createIndex(
  {
     "mmcProductIdentifier" : 1
  },
  {
    name: "mmcProductIdentifier",
    background: true
  }
)



print("=============================================================")
print("collection: mmcProduct")
print("=============================================================")

db.mmcProduct.dropIndex("productSeqId")

db.mmcProduct.createIndex(
  {
     "productSeqId" : 1
  },
  {
    name: "productSeqId",
    background: true
  }
)

db.mmcProduct.dropIndex("ndc")

db.mmcProduct.createIndex(
  {
     "ndc" : 1
  },
  {
    name: "ndc",
    background: true
  }
)



print("=============================================================")
print("collection: packageUnit")
print("=============================================================")

db.packageUnit.dropIndex("packText")

db.packageUnit.createIndex(
  {
     "packText" : 1
  },
  {
    name: "packText",
    background: true
  }
)



print("=============================================================")
print("collection: siteEquipment")
print("=============================================================")

db.siteEquipment.dropIndex("enterpriseProductIdentifier")

db.siteEquipment.createIndex(
  {
     "enterpriseProductIdentifier" : 1
  },
  {
    name: "enterpriseProductIdentifier",
    background: true
  }
)



print("=============================================================")
print("collection:unspsc")
print("=============================================================")

db.unspsc.dropIndex("segmentTitle")

db.unspsc.createIndex(
  {
    "segmentTitle": 1
  },
  {
    name: "segmentTitle",
    background: true
  }
)



db.unspsc.dropIndex("segment")

db.unspsc.createIndex(
  {
    "segment": 1
  },
  {
    name: "segment",
    background: true
  }
)


db.unspsc.dropIndex("family")

db.unspsc.createIndex(
  {
    "family": 1
  },
  {
    name: "family",
    background: true
  }
)


db.unspsc.dropIndex("familyTitle")

db.unspsc.createIndex(
  {
    "familyTitle": 1
  },
  {
    name: "familyTitle",
    background: true
  }
)


db.unspsc.dropIndex("class")

db.unspsc.createIndex(
  {
    "class": 1
  },
  {
    name: "class",
    background: true
  }
)


db.unspsc.dropIndex("classTitle")

db.unspsc.createIndex(
  {
    "classTitle": 1
  },
  {
    name: "classTitle",
    background: true
  }
)


db.unspsc.dropIndex("commodity")

db.unspsc.createIndex(
  {
    "commodity": 1
  },
  {
    name: "commodity",
    background: true
  }
)


db.unspsc.dropIndex("commodityTitle")

db.unspsc.createIndex(
  {
    "commodityTitle": 1
  },
  {
    name: "commodityTitle",
    background: true
  }
)


db.unspsc.dropIndex("key")

db.unspsc.createIndex(
  {
    "key": 1
  },
  {
    name: "key",
    background: true
  }
)
