use realPropertyPlan

print("================================")
print( "collection: Requirement")
print("================================")


db.Requirement.dropIndex("Requirement_siteDodaac_requirementNum_idx");

db.Requirement.createIndex(
  {siteDodaac: 1,
   requirementNumber: 1
  },
  {name: "Requirement_siteDodaac_requirementNum_idx", 
   background: true
  } 
);


db.Requirement.dropIndex("Requirement_siteDodaac_dmlssRequirementNum_idx");

db.Requirement.createIndex(
  {siteDodaac: 1,
   dmlssRequirementNumber: 1
  },
  {name: "Requirement_siteDodaac_dmlssRequirementNum_idx", 
   background: true
  } 
);


db.Requirement.dropIndex("Requirement_workOrderRef_idx");
db.Requirement.createIndex(
   {
	"workOrderRef.id": 1
   }, 
   {
	"name" : "Requirement_workOrderRef_idx",
	background : true
   }
);


print("...partial index for dupe checking of legacy Requirements loaded in from DMLSS...");
db.Requirement.dropIndex("Requirement_siteDodaac_dmlssReqSer_idx"); // TODO Remove this drop stmt after environments no longer have index (replaced by Requirement_siteDodaac_dmlssReqSer_idx_PartialU)
db.Requirement.dropIndex("Requirement_siteDodaac_dmlssReqSer_idx_PartialU");

db.Requirement.createIndex(
  { siteDodaac: 1,
    dmlssRequirementSerial: 1
  },
  { partialFilterExpression: {dmlssRequirementSerial: {$exists: true}},
    unique: true, 
    name: "Requirement_siteDodaac_dmlssReqSer_idx_PartialU",
    background: true
  }
);


db.Requirement.dropIndex("requirementFacets")
db.Requirement.createIndex({
	"typeRef.code" : 1,
	"codeRef.code" : 1,
	"requirementClass" : 1,
	"priorityRef.code" : 1,
	"programFiscalYear" : 1
}, 
{
	"name" : "requirementFacets",
	background : true
});


db.Requirement.dropIndex("Requirement_packageRefId")
db.Requirement.createIndex({
	"packageRefId": 1
}, 
{
	"name" : "Requirement_packageRefId",
	background : true
});




print("================================")
print( "collection: RealPropertyProject")
print("================================")

print("...partial index for dupe checking of legacy Projects loaded in from DMLSS...");
db.RealPropertyProject.dropIndex("RealPropProject_siteDodaac_dmlssProjSer_idx_PartialU");

db.RealPropertyProject.createIndex(
  { siteDodaac: 1,
    dmlssProjectSerial: 1
  },
  { partialFilterExpression: {dmlssProjectSerial: {$exists: true}},
    unique: true, 
    name: "RealPropProject_siteDodaac_dmlssProjSer_idx_PartialU",
    background: true
  }
);
