echo off
mongoexport --db enterpriseCatalog --collection brandGenericList --sort "{_id: 1}" --out enterpriseCatalog\brandGenericList.json
mongoexport --db enterpriseCatalog --collection deaCodeList --sort "{_id: 1}" --out enterpriseCatalog\deaCodeList.json
mongoexport --db enterpriseCatalog --collection dosageFormList --sort "{_id: 1}" --out enterpriseCatalog\dosageFormList.json
mongoexport --db enterpriseCatalog --collection gudidIdentifierTypeList --sort "{_id: 1}" --out enterpriseCatalog\gudidIdentifierTypeList.json
mongoexport --db enterpriseCatalog --collection netContentTextList --sort "{_id: 1}" --out enterpriseCatalog\netContentTextList.json
mongoexport --db enterpriseCatalog --collection WordSubstitution --sort "{searchWord: 1}" --out enterpriseCatalog\WordSubstitution.json
mongoexport --db enterpriseCatalog --collection Business --sort "{business: 1}" --out enterpriseCatalog\Business.json
mongoexport --db enterpriseCatalog --collection ProductNoun --sort "{productNoun: 1}" --out enterpriseCatalog\ProductNoun.json
mongoexport --db enterpriseCatalog --collection ProductType --sort "{productType: 1}" --out enterpriseCatalog\ProductType.json
