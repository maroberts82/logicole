use dmlesSystem


print("=============================================================")
print( "collection: ApplicationHistory")
print("=============================================================")

db.ApplicationHistory.dropIndex("applicationHistory_inputParameters")
db.ApplicationHistory.createIndex(
    { "inputParameters" : 1 },
    {
        name: "applicationHistory_inputParameters",
        background: true
    }
)

db.ApplicationHistory.dropIndex("applicationHistory_application")
db.ApplicationHistory.createIndex(
    { "application" : 1 },
    {
        name: "applicationHistory_application",
        background: true
    }
)

db.ApplicationHistory.dropIndex("applicationHistory_requestorId")
db.ApplicationHistory.createIndex(
    { "requestorId" : 1 },
    {
        name: "applicationHistory_requestorId",
        background: true
    }
)



print("=============================================================")
print( "collection: AuthoritativeSource")
print("=============================================================")

db.AuthoritativeSource.dropIndex("authoritativeSource_code_idxU")
db.AuthoritativeSource.createIndex(
    { "code" : 1 },
    {
      name: "authoritativeSource_code_idxU",
      unique: true,
      background: true
    }
)
