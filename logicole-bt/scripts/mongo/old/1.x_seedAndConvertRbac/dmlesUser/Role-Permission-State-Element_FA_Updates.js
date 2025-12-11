db = db.getSiblingDB('dmlesUser')
//delete the roles
db.Role.deleteOne( { name: "All Role" } )

db.Role.deleteOne( { name: "Site Medical Asset Manager" } )

db.Role.deleteOne( { name: "Site Real Property Asset Manager" } )

db.Role.deleteOne( { name: "DHA Asset Manager" } )

db.Role.deleteOne( { name: "Customer Manager" } )

//Set Role Functional Areas
db.getCollection('Role').update(
    {
        "name" : "EHR",
    },
    {
        $set: { "functionalArea" : "System"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "ABi Management",
    },
    {
        $set: { "functionalArea" : "Abi"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "ABi Search",
    },
    {
        $set: { "functionalArea" : "Abi"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Authorized",
    },
    {
        $set: { "functionalArea" : "User"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Appropriation Viewer",
    },
    {
        $set: { "functionalArea" : "Finance"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Purchasing",
    },
    {
        $set: { "functionalArea" : "Order"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Role Management",
    },
    {
        $set: { "functionalArea" : "User"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Manage Users",
    },
    {
        $set: { "functionalArea" : "User"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Global Access Manager",
    },
    {
        $set: { "functionalArea" : "User"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Read-only User Profile Management",
    },
    {
        $set: { "functionalArea" : "User"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Admin Manager",
    },
    {
        $set: { "functionalArea" : "User"}
    }
);

db.getCollection('Role').update(
    {
        "name" : "Pre Access",
    },
    {
        $set: { "functionalArea" : "User"}
    }
);

//Update permission with functional area Administration
db.getCollection('Permission').update(
    {
        "functionalArea" : "Administration",
    },
    {
        $set: { "functionalArea" : "User"}
    },
	{
		multi: true
	}
);
//Remove permissions with old functional area Catalog
db.Permission.deleteMany(
    {
        "functionalArea" : "Catalog",
    }
);
//Remove permissions with old functional area Real_Estate
db.Permission.deleteMany(
    {
        "functionalArea" : "Real_Estate",
    }
);
//Update states with functional area Administration
db.getCollection('State').update(
    {
        "functionalArea" : "Administration",
    },
    {
        $set: { "functionalArea" : "User"}
    },
	{
		multi: true
	}
);
//Remove states with old functional area Catalog
db.State.deleteMany(
    {
        "functionalArea" : "Catalog",
    }
);
//Remove states with old functiona area Real_Estate
db.State.deleteMany(
    {
        "functionalArea" : "Real_Estate",
    }
);
//Update elements with functional area Administration
db.getCollection('Element').update(
    {
        "functionalArea" : "Administration",
    },
    {
        $set: { "functionalArea" : "User"}
    },
	{
		multi: true
	}
);
//Remove elements with old functional area Catalog
db.Element.deleteMany(
    {
        "functionalArea" : "Catalog",
    }
);
//Remove elements with old functiona area Real_Estate
db.Element.deleteMany(
    {
        "functionalArea" : "Real_Estate",
    }
);
