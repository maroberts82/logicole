use spaceManagement

db.Space.dropIndex("spaceFacets")
db.Space.createIndex({
	"localName" : 1,
	"currentSpaceTypeRef.name" : 1,
	"dmisIdRef.facilityName" : 1
}, 
{
	"name" : "spaceFacets",
	background : true
})

db.Space.dropIndex("status-facilityId")
db.Space.createIndex({
	"isRecordActive" : 1,
	"facilityRef.id" : 1
}, 
{
	"name" : "status-facilityId",
	background : true
})

db.Occupant.dropIndex("occupantFacets")
db.Occupant.createIndex({
	"departmentName" : 1,
	"meprsCode" : 1
}, 
{
	"name" : "occupantFacets",
	background : true
})


db.Occupant.dropIndex("occupant_managedByNode_custId_idxU")
db.Occupant.createIndex(
  {  "managedByNodeRef.id": 1,
     "customerId" : 1
  },
  {
    "name" : "occupant_managedByNode_custId_idxU",
    "background" : true,
    "unique": true,
  }
)
