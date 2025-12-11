use workOrder


print("=============================================================");
print("collection: WorkOrder");
print("=============================================================");


db.WorkOrder.dropIndex("workOrderFacets");
db.WorkOrder.createIndex({
   	    "_metadata.isDeleted" : 1.0,
	    "dmlssWorkRequestState" : 1.0,
	    "managedByOrganizationRef.ancestry" : 1.0,
	    "workOrderNumber" : 1.0,
	    "workOrderDomain" : 1.0,
	    "requestDate" : 1.0,
	    "workflowState.currentStep.name" : 1.0,
	    "dmlssWorkRequestNumber" : 1.0
    },
    {
        "name": "workOrderFacets",
        background: true
    });

db.WorkOrder.dropIndex("workOrderStepName");
db.WorkOrder.createIndex({
        "workflowState.currentStep.name": 1.0
    },
    {
        "name": "workOrderStepName",
        background: true
    });


db.WorkOrder.dropIndex("workOrderScheduleRef");
db.WorkOrder.createIndex({
        "scheduleRef.id": 1.0
    },
    {
        "name": "workOrderScheduleRef",
        background: true
    });

db.WorkOrder.dropIndex("workOrderRequirementRef");
db.WorkOrder.createIndex({
        "requirementRef.id": 1.0
    },
    {
        "name": "workOrderRequirementRef",
        background: true
    });

db.WorkOrder.dropIndex("workOrderSpaceRefs");
db.WorkOrder.createIndex({
        "spaceRefs.id": 1.0,
        "spaceRefs.identifier": 1.0
    },
    {
        "name": "workOrderSpaceRefs",
        background: true
    });


db.WorkOrder.dropIndex("workOrderNumber_idxU");
db.WorkOrder.createIndex({
        "workOrderNumber": 1.0
    },
    {
        name: "workOrderNumber_idxU",
        background: true,
        unique: true
    }
);

db.WorkOrder.dropIndex("externalWorkOrder_managedByOrgRef_idx");
db.WorkOrder.createIndex({
        "externalWorkOrderId": 1.0,
        "managedByOrganizationRef.id": 1.0
    },
    {
        name: "externalWorkOrder_managedByOrgRef_idx",
        background: true
    }
);

print("...partial index for dupe checking of legacy Work Requests loaded in from DMLSS...");
db.WorkOrder.dropIndex("WorkOrder_siteDodaac_dmlssWorkReqSerial_idx_PartialU");

db.WorkOrder.createIndex(
    {
        'facilityRef.siteDodaac': 1,
        dmlssWorkRequestSerial: 1
    },
    {
        partialFilterExpression: {dmlssWorkRequestSerial: {$exists: true}},
        unique: true,
        name: "WorkOrder_siteDodaac_dmlssWorkReqSerial_idx_PartialU",
        background: true
    }
);

  
db.WorkOrder.dropIndex("managedByOrgAncestry");
db.WorkOrder.createIndex(
	{
		"managedByOrganizationRef.ancestry": 1.0,
    },
    {
        name: "managedByOrgAncestry",
        background: true
    }
);
print("=============================================================");
print("collection: CmmsErrorType");
print("=============================================================");

db.CmmsErrorType.dropIndex("cmmsErrorType_idxU");
db.CmmsErrorType.createIndex({
        "errorType": 1.0
    },
    {
        name: "cmmsErrorType_idxU",
        background: true,
        unique: true
    }
);


print("=============================================================");
print("collection: CmmsError");
print("=============================================================");
db.CmmsError.dropIndex("cmmsError_search");
db.CmmsError.createIndex({
        "actionDate": 1.0,
        "facilityRef.id": 1.0,
        "siteRef.id": 1.0,
        "managedByOrganizationRef.id": 1.0
    },
    {
        name: "cmmsError_search",
        background: true
    }
);

db.CmmsError.dropIndex("cmmsError_workOrderId");
db.CmmsError.createIndex({
        "workOrderId": 1.0
    },
    {
        name: "cmmsError_workOrderId",
        background: true
    }
);

db.CmmsError.dropIndex("cmmsError_externalWorkOrderId");
db.CmmsError.createIndex({
        "externalWorkOrderId": 1.0
    },
    {
        name: "cmmsError_externalWorkOrderId",
        background: true
    }
);

db.CmmsError.dropIndex("cmmsError_managedByOrgAncestry");
db.CmmsError.createIndex({
        "managedByOrganizationRef.ancestry": 1.0
    },
    {
        name: "cmmsError_managedByOrgAncestry",
        background: true
    }
);

print("=============================================================");
print("Medical Equipment Work Order Facets");
print("=============================================================");

db.WorkOrder.dropIndex("medicalEquipmentWorkOrderFacets");
db.WorkOrder.createIndex({
        "workOrderNumber": 1.0,
        "workOrderDomain": 1.0
    },
    {
        "name": "medicalEquipmentWorkOrderFacets",
        background: true
    }
);