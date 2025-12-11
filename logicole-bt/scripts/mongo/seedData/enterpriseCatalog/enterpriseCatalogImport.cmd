echo off
mongoimport --db enterpriseCatalog --collection brandGenericList --file enterpriseCatalog\brandGenericList.json --drop
mongoimport --db enterpriseCatalog --collection deaCodeList --file enterpriseCatalog\deaCodeList.json --drop
mongoimport --db enterpriseCatalog --collection dosageFormList --file enterpriseCatalog\dosageFormList.json --drop
mongoimport --db enterpriseCatalog --collection gudidIdentifierTypeList --file enterpriseCatalog\gudidIdentifierTypeList.json --drop
mongoimport --db enterpriseCatalog --collection netContentTextList --file enterpriseCatalog\netContentTextList.json --drop
mongoimport --db enterpriseCatalog --collection WordSubstitution --file enterpriseCatalog\WordSubstitution.json --drop --maintainInsertionOrder 
mongoimport --db enterpriseCatalog --collection Business --file enterpriseCatalog\BusinessName.json --drop --maintainInsertionOrder
mongoimport --db enterpriseCatalog --collection ProductNoun --file enterpriseCatalog\ProductNoun.json --drop --maintainInsertionOrder 
mongoimport --db enterpriseCatalog --collection ProductType --file enterpriseCatalog\ProductType.json --drop --maintainInsertionOrder 
mongoimport --db enterpriseCatalog --collection PackageUnit --file enterpriseCatalog\PackageUnit.json --drop --maintainInsertionOrder 