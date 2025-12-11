use dmlesInternal


print("=============================================================")
print("collection: DeploymentHistory")
print("=============================================================")

db.DeploymentHistory.dropIndex("DeploymentHistory_comp_depType_relTag_dataChg_idxU")

db.DeploymentHistory.createIndex(
  {
    "component" : 1.0,
    "deploymentType" : 1.0,
    "releaseTag" : 1.0,
    "dataChangeId" : 1.0
  },
  {
    name: "DeploymentHistory_comp_depType_relTag_dataChg_idxU", 
    unique: true,
    background : true
  }
)
