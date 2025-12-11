use enterpriseCatalog

print("=============================================================")
print("collection: abiCatalog")
print("=============================================================")

db.abiCatalog.dropIndexes()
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

db.abiCatalogStaging.dropIndexes()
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
db.abiCatalogStaging.createIndex(
  {
    "commodityType" : 1
  },
  { 
    name: "commodityType",
    background: true
  }
)
db.abiCatalogStaging.createIndex(
  {
    "enterpriseProductIdentifier" : 1
  },
  {
    name: "enterpriseProductIdentifier",
    background: true
  }
)
db.abiCatalogStaging.createIndex(
  {
    "mmcProductIdentifier": 1
  },
  {
    name: "mmcProductIdentifier",
    background: true
  }
)
db.abiCatalogStaging.createIndex(
  {
    "inUseIndicator": 1
  },
  {
    name: "inUseIndicator",
    background: true
  }
)
db.abiCatalogStaging.createIndex(
  {
    "mergedTo": 1
  },
  { 
    name: "mergedTo",
    background: true
  }
)
db.abiCatalogStaging.createIndex(
  {
    "catalogSource": 1
  },
  { 
    name: "catalogSource",
    background: true
  }
)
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

db.commodityClass.dropIndexes()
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
db.commodityType.dropIndexes()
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

db.genericIdUnspscMap.dropIndexes()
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
db.gtinPackaging.dropIndexes()
db.gtinPackaging.createIndex(
  {
     "gtin1" : 1
  },
  {
    name: "gtin1",
    background: true
  }
)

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
db.hcpcsImplant.dropIndexes()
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
db.mmcNsnMap.dropIndexes()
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
db.mmcPackaging.dropIndexes()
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
db.mmcProduct.dropIndexes()
db.mmcProduct.createIndex(
  {
     "productSeqId" : 1
  },
  {
    name: "productSeqId",
    background: true
  }
)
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
db.packageUnit.dropIndexes()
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
db.siteEquipment.dropIndexes()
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
db.unspsc.dropIndexes()
db.unspsc.createIndex(
  {
    "segmentTitle": 1
  },
  {
    name: "segmentTitle",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "segment": 1
  },
  {
    name: "segment",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "family": 1
  },
  {
    name: "family",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "familyTitle": 1
  },
  {
    name: "familyTitle",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "class": 1
  },
  {
    name: "class",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "classTitle": 1
  },
  {
    name: "classTitle",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "commodity": 1
  },
  {
    name: "commodity",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "commodityTitle": 1
  },
  {
    name: "commodityTitle",
    background: true
  }
)
db.unspsc.createIndex(
  {
    "key": 1
  },
  {
    name: "key",
    background: true
  }
)

print("================================")
print( "collection: Item")
print("================================")
db.Item.dropIndexes()
db.Item.createIndex({"enterpriseProductIdentifier": 1}, {"name": "enterpriseProductIdentifier", background: true})
db.Item.createIndex({"manufacturerCatalogNumber" : 1.0, "manufacturer" : 1.0}, {"name" : "manufacturerCatalogNumber_manufacturer","background" : true})
db.Item.createIndex({"ndc": 1}, {"name": "ndc", background: true})
db.Item.createIndex(
   {
	  "enterpriseProductIdentifier": 1, 
	  "ndc": 1, 
	  "manufacturer": 1, 
	  "commodityType": 1, 
	  "productType": 1, 
	  "productProperties": 1, 
	  "sizeShape": 1
	}, 
	{
		"name": "facets", 
		background: true
	}
)
db.Item.createIndex(
   {
      "clinicalDescription": "text",
      "commonModel": "text",
      "deviceText": "text",
      "ecriStandardizedManufacturer": "text",
      "enterpriseProductIdentifier": "text",
      "longItemDescription": "text",
      "manufacturer": "text",
      "manufacturerCatalogNumber": "text",
      "packaging.barcodes": "text",
      "packaging.enterprisePackageIdentifier": "text",
      "packaging.gtin": "text",
      "packaging.nsn": "text",
      "packaging.otherPackageIdentifiers": "text",
      "ndc": "text",
      "secondaryProductIdentifiers.identifier": "text",
      "shortItemDescription": "text",
      "unspscCommodity": "text"
	},
   {
     weights: {
      "clinicalDescription": 8,
      "commonModel": 5,
      "deviceText": 5,
      "ecriStandardizedManufacturer": 5,
      "enterpriseProductIdentifier": 10,
      "longItemDescription": 8,
      "manufacturer": 8,
      "manufacturerCatalogNumber": 10,
      "packaging.barcodes": 9,
      "packaging.enterprisePackageIdentifier": 10,
      "packaging.gtin": 10,
      "packaging.nsn": 9,
      "packaging.otherPackageIdentifiers": 10,
      "ndc": 10,
      "secondaryProductIdentifiers.identifier": 6,
      "shortItemDescription": 8,
      "unspscCommodity": 5
     },
     name: "weightedTextIndex",
     background: true
   }
)
