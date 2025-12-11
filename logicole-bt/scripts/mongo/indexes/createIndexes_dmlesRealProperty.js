use dmlesRealProperty

print("================================")
print( "collection: RpimInstallation")
print("================================")

db.RpimInstallation.dropIndex("RpimInstallation_installationCode_idx");

db.RpimInstallation.createIndex(
  {installationCode: 1},
  {name: "RpimInstallation_installationCode_idx", 
   background: true
  } 
);


print("================================")
print( "collection: RpimSite")
print("================================")

db.RpimSite.dropIndex("RpimSite_realPropertySiteUniqueIdentifier_idx");

db.RpimSite.createIndex(
  {realPropertySiteUniqueIdentifier: 1},
  {name: "RpimSite_realPropertySiteUniqueIdentifier_idx", 
   background: true
  } 
);


print("================================")
print( "collection: RpimAsset")
print("================================")

db.RpimAsset.dropIndex("RpimAsset_rpsuid_rpuid_idx");

db.RpimAsset.createIndex(
  {realPropertySiteUniqueIdentifier: 1,
   realPropertyUniqueIdentifier: 1
  },
  {name: "RpimAsset_rpsuid_rpuid_idx", 
   background: true
  } 
);

db.RpimAsset.dropIndex("RpimAsset_realPropertyUniqueIdentifier_idx");

db.RpimAsset.createIndex(
  {realPropertyUniqueIdentifier: 1},
  {name: "RpimAsset_realPropertyUniqueIdentifier_idx", 
   background: true
  } 
);

