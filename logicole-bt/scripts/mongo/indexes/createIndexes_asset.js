use asset

print("=============================================================");
print("collection: Asset");
print("     This index is case- and diacritic-insensitive.");
print("        The latter means that accent symbols will also be ignored like case.")
print("     This is set by the collation values.")
print("=============================================================");

db.Asset.dropIndex("Asset_idxU");

db.Asset.createIndex(
    {
        "identifier": 1,
        "locationInformation.facilityRef.id": 1
    },
    {
        name: "Asset_idxU",
        unique: true,
        background: true,
        collation: {locale: 'en', strength: 1}
    }
);

print("=============================================================");
print("collection: AssetGroup");
print("     This index is case- and diacritic-insensitive.");
print("        The latter means that accent symbols will also be ignored like case.")
print("     This is set by the collation values.")
print("=============================================================");

db.AssetGroup.dropIndex("AssetGroup_idxU");

db.AssetGroup.createIndex(
    {
        "assetGroupName": 1,
        "facilityRef.id": 1
    },
    {
        name: "AssetGroup_idxU",
        unique: true,
        background: true,
        collation: {locale: 'en', strength: 1}
    }
);

print("=============================================================");
print("collection: MaintenanceProcedure");
print("=============================================================");


db.MaintenanceProcedure.dropIndex("MaintenanceProcedure_idxU");
db.MaintenanceProcedure.dropIndex("MaintenanceProcedure_idxPartialU");
db.runCommand(
     {
        createIndexes: "MaintenanceProcedure",
        indexes: [
                    {
                       key:  { 
                                procedureIdentifier: 1,
                                'authoritativeSourceRef.id': 1,
                                'owningOrganizationRef.id': 1
                             },
                          partialFilterExpression: {'_metadata.isDeleted': false},
                          name: "MaintenanceProcedure_idxPartialU",
                          background: true,
                          unique: true
                      }
                  ]
     }
);


db.MaintenanceProcedure.dropIndex("maintenanceProcedureFacets");
db.MaintenanceProcedure.createIndex({
        "procedureIdentifier": 1,
        "procedureType": 1,
        "isActive": 1,
        "frequencyRef.name": 1,
        "skillRef.name": 1,
        "facilitySystemRef.description": 1,
        "facilitySubsystemRef.description": 1,
        "assemblyCategoryRef.description": 1,
        "nomenclatureRef.nomenclatureText": 1,
        "clonedProcedureId": 1,
        "owningOrganizationRef.id": 1
    },
    {
        "name": "maintenanceProcedureFacets",
        background: true
    });


print("...partial index for dupe checking of legacy MaintenanceProcedures loaded in from DMLSS...");
db.MaintenanceProcedure.dropIndex("MaintProc_owningOrg_procType_dmlssSerial_idxPartialU");

db.MaintenanceProcedure.createIndex(
  { 'owningOrganizationRef.id': 1,
    procedureType: 1,
    dmlssProcSerial: 1
  },
  { partialFilterExpression: {dmlssProcSerial: {$exists: true}},
    unique: true, 
    name: "MaintProc_owningOrg_procType_dmlssSerial_idxPartialU",
    background: true
  }
);



print("=============================================================");
print("collection: Schedule");
print("=============================================================");

db.Schedule.dropIndex("Schedule_assetRefId_idx");

db.Schedule.createIndex(
    {"assetRefs.id": 1},
    {
        name: "Schedule_assetRefId_idx",
        unique: false,
        background: true
    }
);

db.Schedule.dropIndex("Schedule_maintenanceProcedureRefId_idx");

db.Schedule.createIndex(
    {"maintenanceProcedureRef.id": 1},
    {
        name: "Schedule_maintenanceProcedureRefId_idx",
        unique: false,
        background: true
    }
);

db.Schedule.dropIndex("maintenanceScheduleFacets");

db.Schedule.createIndex({
        "scheduleIdentifier": 1,
        "maintenanceProcedureRef.procedureIdentifier": 1,
        "assetRefs.name": 1,
        "scheduleBusinessContact.personnel.contact.firstName": 1,
        "scheduleBusinessContact.personnel.contact.lastName": 1,
        "scheduleBusinessContact.businessContactRef.name": 1,
        "scheduleBusinessContact.contactName": 1,
        "isQualityAssuranceRequired": 1,
        "isQualityControlRequired": 1,
        "startDate": 1,
        "endDate.id": 1,
        "recurrence.recurrenceType": 1
    },
    {
        name: "maintenanceScheduleFacets",
        background: true
    });


print("...partial index for dupe checking of legacy Schedules loaded in from DMLSS...");
db.Schedule.dropIndex("Schedule_siteDodaac_dmlssSchedSerial_idx_PartialU");

db.Schedule.createIndex(
  { 'facilityRef.siteDodaac': 1,
    dmlssScheduleSerial: 1
  },
  { partialFilterExpression: {dmlssScheduleSerial: {$exists: true}},
    unique: true, 
    name: "Schedule_siteDodaac_dmlssSchedSerial_idx_PartialU",
    background: true
  }
);


print("================================")
print("collection: Nomenclature")
print("================================")

db.Nomenclature.dropIndex("Nomenclature_idx");

db.Nomenclature.createIndex(
    { 'assetType': 1,
      'isActive': 1
    },
    {
        name: "Nomenclature_idxU",
        unique: false,
        background: true
    }
);

db.Nomenclature.dropIndex("nomenclatureCode_1");

db.Nomenclature.createIndex(
    {
        "nomenclatureCode": 1,
        "nomenclatureText": 1
    },
    {
        name: "nomenclatureCode_1",
        unique: false,
        background: true
    }
);

print("================================")
print( "AuthoritativeSpaceEquipmentCriteria")
print("================================")

db.AuthoritativeSpaceEquipmentCriteria.dropIndex("authoritativeSpaceEquipmentCriteriaJsn_indx");

db.AuthoritativeSpaceEquipmentCriteria.createIndex(
    {
        "jsn": 1,
        "contentName": 1,
        "roomCode": 1,
        "roomName": 1
    },
    {
        name: "authoritativeSpaceEquipmentCriteriaJsn_indx",
        unique: false,
        background: true
    }
);

print("================================")
print( "SpaceEquipmentCriteria")
print("================================")

db.SpaceEquipmentCriteria.dropIndex("spaceEquipmentCriteriaJsn_indx");

db.SpaceEquipmentCriteria.createIndex(
    {
        "jsn": 1,
        "contentName": 1,
        "roomCode": 1,
        "roomName": 1
    },
    {
        name: "spaceEquipmentCriteriaJsn_indx",
        unique: false,
        background: true
    }
);

print("================================")
print( "MilitaryStandard1691")
print("================================")

db.MilitaryStandard1691.dropIndex("militaryStandard1691Jsn_indx");

db.MilitaryStandard1691.createIndex(
    {
        "jsn": 1,
        "nomenclature": 1,
        "lastModified": 1
    },
    {
        name: "militaryStandard1691Jsn_indx",
        unique: false,
        background: true
    }
);



print("================================")
print( "BusinessContact")
print("================================")

db.BusinessContact.dropIndex("businessContact_contactId_idxU");
db.BusinessContact.dropIndex("businessContact_contactId_idx");

db.BusinessContact.createIndex(
    {
        "contacts.contactId": 1
    },
    {
        name: "businessContact_contactId_idx",
        background: true
    }
);


//print("================================")
//print( "collection: (collection name)")
//print("================================")
