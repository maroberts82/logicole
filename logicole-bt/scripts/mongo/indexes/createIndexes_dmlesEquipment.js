use dmlesEquipment


print("=============================================================")
print("collection: EquipmentRecords")
print("=============================================================")

db.EquipmentRecords.dropIndex( "siteDoDDAC_1_meId_1")

db.EquipmentRecords.createIndex(
  {
    "siteDoDDAC" : 1,
    "meId" : 1
  },
  {
    name : "siteDoDDAC_1_meId_1", 
    unique: true,
    background : true
  }
)

db.EquipmentRecords.dropIndex( "EquipmentRecords_meEcnId_idx")

db.EquipmentRecords.createIndex(
  {
    "meEcnId" : 1
  },
  { 
    name: "EquipmentRecords_meEcnId_idx",
    background: true
  }
)

db.EquipmentRecords.dropIndex( "EquipmentRecords_deviceCd_idx")

db.EquipmentRecords.createIndex(
  {
    "deviceCd" : 1
  },
  { 
    name: "EquipmentRecords_deviceCd_idx",
    background: true
  }
)

db.EquipmentRecords.dropIndex( "EquipmentRecords_deleteInd_idx")

db.EquipmentRecords.createIndex(
  {
    "deleteInd" : 1
  },
  { 
    name: "EquipmentRecords_deleteInd_idx",
    background: true
  }
)

db.EquipmentRecords.dropIndex( "siteDoDDAC_deleteInd_meWrmPeactmCd_eiAccntblCd_eiMaintReqrCd_idx")

db.EquipmentRecords.createIndex(
  {   
      "siteDoDDAC" : 1,
      "deleteInd" : 1,
      "meWrmPeactmCd" :1,
      "eiAccntblCd" : 1,
      "eiMaintReqrCd" : 1
 },
  { 
    name : "siteDoDDAC_deleteInd_meWrmPeactmCd_eiAccntblCd_eiMaintReqrCd_idx",
    background: true
  }
);




print("=============================================================")
print("collection: EquipmentRequest")
print("=============================================================")

db.EquipmentRequest.dropIndex( "EquipmentRequest_requestInfoSubmitterUserId_idx")

db.EquipmentRequest.createIndex(
  {
    "requestInformation.submitter.userId" : 1
  },
  {
    name: "EquipmentRequest_requestInfoSubmitterUserId_idx",
    background : true
  }
)



db.EquipmentRequest.dropIndex("EquipmentRequest_requestInfoSubmitterNoderefId_idx")

db.EquipmentRequest.createIndex(
  {"requestInformation.submitter.nodeRef.id" : 1},
  { 
    name: "EquipmentRequest_requestInfoSubmitterNoderefId_idx",
    background : true
  }
)





print("=============================================================")
print("collection: EquipmentRequestWorkflowProcess")
print("=============================================================")

db.EquipmentRequestWorkflowProcess.dropIndex("EquipmentReqWorkProcess_currentNodeRefId_idx")

db.EquipmentRequestWorkflowProcess.createIndex(
  {
    "currentNodeRef.id" : 1
  },
  {
    name: "EquipmentReqWorkProcess_currentNodeRefId_idx",
    background : true
  }
)



db.EquipmentRequestWorkflowProcess.dropIndex("EquipmentReqWorkProcess_requestId_idx")

db.EquipmentRequestWorkflowProcess.createIndex(
  {
    "requestId" : 1
  },
  {
    name: "EquipmentReqWorkProcess_requestId_idx",
    background : true
  }
)



db.EquipmentRequestWorkflowProcess.dropIndex("EquipmentReqWorkProcess_levelsNodeRef_idx")

db.EquipmentRequestWorkflowProcess.createIndex(
  {
    "levels.nodeRef" : 1
  },
  {
    name: "EquipmentReqWorkProcess_levelsNodeRef_idx",
    background : true
  }
)



db.EquipmentRequestWorkflowProcess.dropIndex("EquipmentReqWorkProcess_isCompleted_idx")

db.EquipmentRequestWorkflowProcess.createIndex(
  {
    "isCompleted" : 1
  },
  {
    name: "EquipmentReqWorkProcess_isCompleted_idx",
    background : true
  }
)


db.Device.dropIndex("Device_deviceCode_nomenclature_isRetired_idx")

db.Device.createIndex(
  {
    "deviceCode" : 1,
	"nomenclature" : 1,
	"isRetired" : 1
  },
  {
    name: "Device_deviceCode_nomenclature_isRetired_idx",
    background : true
  }
)

db.EquipManufacturer.dropIndex("EquipManufacturer_organizationNm_deleteInd_idx")

db.EquipManufacturer.createIndex(
    {
        "organizationNm" : 1,
        "deleteInd" : 1
    },
    {
        name: "EquipManufacturer_organizationNm_deleteInd_idx",
        background : true
    }
)

db.EquipManufacturer.dropIndex("EquipRecord_siteOrgId_deleteInd_idx")

db.EquipManufacturer.createIndex(
    {
        "siteOrgId" : 1,
        "deleteInd" : 1
    },
    {
        name: "EquipRecord_organizationNm_deleteInd_idx",
        background : true
    }
)

db.EquipManufacturer.dropIndex("EquipRecord_custOrgSerial_deleteInd_idx")

db.EquipManufacturer.createIndex(
    {
        "custOrgSerial" : 1,
        "deleteInd" : 1
    },
    {
        name: "EquipRecord_custOrgSerial_deleteInd_idx",
        background : true
    }
)

db.EquipManufacturer.dropIndex("EquipRecord_productEnterpriseProductIdentifier_deleteInd_idx")

db.EquipManufacturer.createIndex(
    {
        "product.enterpriseProductIdentifier" : 1,
        "deleteInd" : 1
    },
    {
        name: "EquipRecord_productEnterpriseProductIdentifier_deleteInd_idx",
        background : true
    }
)
