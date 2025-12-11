use dmlesUser



print()
print("=============================================================")
print("collection: Element")
print("=============================================================")
use dmlesUser
db.Element.dropIndex("Element_name_idxU")

db.Element.createIndex(
  {
    "name" : 1
  },
  { 
    name: "Element_name_idxU",
    unique: true,
    background : true
  }
)


print()
print("=============================================================")
print("collection: Endpoint")
print("=============================================================")
use dmlesUser
db.Endpoint.dropIndex("Endpoint_businessMethod_idxU")

db.Endpoint.createIndex(
  {
    "businessMethod": 1
  },
  { 
    name: "Endpoint_businessMethod_idxU",
    unique: true,
    background : true
  }
)



print()
print("=============================================================")
print("collection: State")
print("=============================================================")
use dmlesUser
db.State.dropIndex("State_name_idxU")

db.State.createIndex(
  {
    "name" : 1
  },
  { 
    name: "State_name_idxU",
    unique: true, 
    background : true
  }
)



print()
print("=============================================================")
print("collection: Permission")
print("=============================================================")
use dmlesUser
db.Permission.dropIndex("Permission_name_idxU")

db.Permission.createIndex(
  {
    "name" : 1
  },
  { 
    name: "Permission_name_idxU",
    unique: true,
    background : true
  }
)


print()
print("=============================================================")
print("collection: Role")
print("=============================================================")
use dmlesUser
db.Role.dropIndex("Role_name_idxU")

db.Role.createIndex(
  {
    "name" : 1
  },
  { 
    name: "Role_name_idxU",
    unique: true,
    background : true
  }
)

