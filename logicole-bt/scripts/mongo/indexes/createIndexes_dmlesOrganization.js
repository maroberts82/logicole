use dmlesOrganization


print("=============================================================")
print("collection: Node")
print("=============================================================")


db.Node.dropIndex("Node_treeLevel_idx")

db.Node.createIndex(
  {
    "treeLevel" : 1
  },
  {
    name: "Node_treeLevel_idx",
    background : true
  }
)
