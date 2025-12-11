use finance

print("=============================================================");
print("collection: ReconciliationPeriod");
print("=============================================================");


db.ReconciliationPeriod.dropIndex("reconciliationPeriod_idxU");
db.ReconciliationPeriod.createIndex({
        "purchaseCardRef.id": 1.0,
        "endDate": 1.0
    },
    {
        name: "reconciliationPeriod_idxU",
        background: true,
        unique: true
    }
);

print("=============================================================");
print("collection: FundingSource");
print("=============================================================");


db.fundingSource.dropIndex("uniqueHash_idxU");
db.fundingSource.createIndex({
        "uniqueHash": 1.0
    },
    {
        name: "uniqueHash_idxU",
        background: true,
        unique: true
    }
);

db.fundingSource.dropIndex("association_idxU");
db.fundingSource.createIndex({
        "association": 1.0
    },
    {
        name: "association_idxU",
        background: true,
        unique: false
    }
);

db.fundingSource.dropIndex("fundingSourceMigrationKey_idxU");
db.fundingSource.createIndex({
        "migrationKey": 1.0
    },
    {
        name: "fundingSourceMigrationKey_idxU",
        background: true,
        unique: false
    }
);

print("=============================================================");
print("collection: FundingNode");
print("=============================================================");

db.fundingNode.dropIndex("childId_idxU");
db.fundingNode.createIndex({
        "children.id": 1.0
    },
    {
        name: "childId_idxU",
        background: true,
        unique: true
    }
);

db.fundingNode.dropIndex("authorizedOrgUsage_idxU");
db.fundingNode.createIndex({
        "authorizedOrgs.nodeRef.id": 1.0,
        "usage": 1.0
    },
    {
        name: "authorizedOrgUsage_idxU",
        background: true,
        unique: true
    }
);

db.fundingNode.dropIndex("fundingNodeMigrationKey_idxU");
db.fundingNode.createIndex({
        "migrationKey": 1.0
    },
    {
        name: "fundingNodeMigrationKey_idxU",
        background: true,
        unique: true
    }
);

db.fundingNode.dropIndex("fundingNodeChildMigrationKey_idxU");
db.fundingNode.createIndex({
        "children.migrationKey": 1.0
    },
    {
        name: "fundingNodeChildMigrationKey_idxU",
        background: true,
        unique: true
    }
);
