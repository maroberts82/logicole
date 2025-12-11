use maintenance


print("================================")
print("MaintenancePlan")
print("================================")

db.MaintenancePlan.dropIndex("MaintenancePlanFacets");
db.runCommand(
  {
    createIndexes: "MaintenancePlan",
    indexes: [
      {
        key: {
          "nomenclatureRef.nomenclatureCode": 1,
          "nomenclatureRef.nomenclatureText": 1,
          "itemRef.manufacturer": 1,
          "itemRef.enterpriseProductIdentifier": 1,
          "managedByOrganizationRef.ancestry": 1,
          "_metadata.isDeleted": 1
        },
        name: "MaintenancePlanFacets",
        background: true
      }
    ]
  }
);

db.MaintenancePlan.dropIndex("MaintenancePlan_idxUPart");
db.runCommand(
	{
		createIndexes: "MaintenancePlan",
		indexes: [
			{
				key: {
					"managedByNodeRef.id": 1.0,
					"nomenclatureRef.id": 1.0,
					"_metadata.isDeleted": 1.0,
					"itemRef.id": 1.0,
					"assetRef.id": 1.0
				},
				partialFilterExpression: {'_metadata.isDeleted': false},
				name: "MaintenancePlan_idxUPart",
				background: true,
				unique: true
			}
		]
	}
);


print("================================")
print("Technician")
print("================================")

db = db.getSiblingDB('maintenance')
var statusDoc = db.runCommand(
	{
		dropIndexes: "Technician",
		index: "Technician_idxU"
	}
)

db = db.getSiblingDB('maintenance')
var statusDoc = db.runCommand(
  {
    createIndexes: "Technician",
    indexes: [
        {
            key: {
            	 "pkiDn" : 1.0
            },
            name: "Technician_idxU",
            background: true,
			unique: true
        }
    ]
  }
)


db = db.getSiblingDB('maintenance')
var statusDoc = db.runCommand(
    {
        dropIndexes: "Technician",
        index: "TechnicianFacets"
    }
)


var statusDoc = db.runCommand(
	{
		createIndexes: "Technician",
		indexes: [
			{
				key: {
					 "technicianNodes.nodeRef.ancestry" : 1.0,
					 "technicianNodes.isActive" : 1.0,
					 "technicianNodes.departureDate" : 1.0
				},
				name: "TechnicianFacets",
				unique: false,
				background : true
			}
		]
	}
)


print("========================================")
print( "collection: (TestEquipmentSpecialTool)")
print("========================================")


var statusDoc = db.runCommand(
	{
		dropIndexes: "TestEquipmentSpecialTool",
		index: "TestEquipmentSpecialTool_idxUPart"
	}
)

var statusDoc = db.runCommand(
   {
      createIndexes: "TestEquipmentSpecialTool",
      indexes: [
                  {
                    key: {
                      "managedByNodeRef.id": 1.0,
                      "description": 1.0
                    },
                    partialFilterExpression: {'_metadata.isDeleted': false},
                    name: "TestEquipmentSpecialTool_idxUPart",
                    background: true,
                    unique: true
                  }
               ]
   }
)


//print("================================")
//print( "collection: (collection name)")
//print("================================")
