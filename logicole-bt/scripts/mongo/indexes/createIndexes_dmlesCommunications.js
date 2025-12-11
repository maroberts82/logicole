use dmlesCommunications

print()
print("=============================================================")
print("collection: ImageData")
print("=============================================================")

db.ImageData.dropIndex("ImageData_type_subtype_idx");
db.ImageData.createIndex(
  { "type": 1,
    "subtype": 1 
  },
  { 
    name: "ImageData_type_subtype_idx",
    background: true 
  }
);

db.ImageData.dropIndex("ImageData_responseUuid_idxU");
db.ImageData.createIndex(
  { "responseUuid": 1 },
  {
      name: "ImageData_responseUuid_idxU",
      unique: true,
      background: true
  }
);

print()
print("=============================================================")
print("collection: CommunicationsMaximoResponse")
print("=============================================================")

db.CommunicationsMaximoResponse.dropIndex("CommunicationsMaximoResponse_requestUuid_idxU");
db.CommunicationsMaximoResponse.createIndex(
  { "requestUuid": 1 },
  {
      name: "CommunicationsMaximoResponse_requestUuid_idxU",
      unique: true,
      background: true
  }
);

print()
print("=============================================================")
print("collection: ResponseAudit")
print("=============================================================")

db.ResponseAudit.dropIndex("ResponseAudit_requestUuid_idxU");
db.ResponseAudit.createIndex(
  { "requestUuid": 1 },
  {
      name: "ResponseAudit_requestUuid_idxU",
      unique: true,
      background: true
  }
);

db.ResponseAudit.dropIndex("ResponseAudit_imageDataId_idxU");
db.ResponseAudit.createIndex(
  { "imageDataId": 1 },
  {
      name: "ResponseAudit_imageDataId_idxU",
      unique: true,
      background: true
  }
);

db.ResponseAudit.dropIndex("ResponseAudit_owningOrgRefId_idx");
db.ResponseAudit.createIndex(
  { "owningOrgRef.id": 1 },
  {
      name: "ResponseAudit_owningOrgRefId_idx",
      unique: false,
      background: true
  }
);


print()
print("=============================================================")
print("collection: CommunicationResponse")
print("=============================================================")

db.CommunicationResponse.dropIndex("CommunicationResponse_requestUuid_idxU");
db.CommunicationResponse.createIndex(
  { "requestUuid": 1 },
  {
      name: "CommunicationResponse_requestUuid_idxU",
      unique: true,
      background: true
  }
);
db.CommunicationResponse.dropIndex("CommunicationResponse_imageDataId_idxU");
db.CommunicationResponse.createIndex(
  { "imageDataId": 1 },
  {
      name: "CommunicationResponse_imageDataId_idxU",
      unique: true,
      background: true
  }
);


print()
print("=============================================================")
print("collection: EntityGlobalLocationNumber")
print("=============================================================")

db.EntityGlobalLocationNumber.dropIndex("EntityGlobalLocationNumber_entityIdentifier_idxU");
db.EntityGlobalLocationNumber.createIndex(
  { "entityIdentifier": 1 },
  {
      name: "EntityGlobalLocationNumber_entityIdentifier_idxU",
      unique: false,
      background: true
  }
);
db.EntityGlobalLocationNumber.dropIndex("EntityGlobalLocationNumber_duns_idxU");
db.EntityGlobalLocationNumber.createIndex(
  { "duns": 1 },
  {
      name: "EntityGlobalLocationNumber_duns_idxU",
      unique: false,
      background: true
  }
);
db.EntityGlobalLocationNumber.dropIndex("EntityGlobalLocationNumber_globalLocationNumber_idxU");
db.EntityGlobalLocationNumber.createIndex(
  { "globalLocationNumber": 1 },
  {
      name: "EntityGlobalLocationNumber_globalLocationNumber_idxU",
      unique: false,
      background: true
  }
);
