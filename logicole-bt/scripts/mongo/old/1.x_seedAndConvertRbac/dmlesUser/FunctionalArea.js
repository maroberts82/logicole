db = db.getSiblingDB('dmlesUser')
db.getCollection('FunctionalArea').update(
    {
        "option" : "Abi",
        "displayName" : "Abi",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Asset",
        "displayName" : "Asset",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Communications",
        "displayName" : "Communications",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Delivery",
        "displayName" : "Delivery",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "History",
        "displayName" : "History",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Order",
        "displayName" : "Order",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Organization",
        "displayName" : "Organization",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Receipt",
        "displayName" : "Receipt",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "System",
        "displayName" : "System",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "User",
        "displayName" : "User",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Other",
        "displayName" : "Other",
        "_isDeleted" : false,
        "isActive" : true
    },
    {
        $set: { "isActive" : true}
    }, 
    {
        "upsert" : true  
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Equipment_Request",
    },
    {
        $set: { "isActive" : true}
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Finance",
    },
    {
        $set: { "isActive" : true}
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Inventory",
    },
    {
        $set: { "isActive" : true}
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Buyer",
    },
    {
        $set: { "isActive" : true}
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Seller",
    },
    {
        $set: { "isActive" : true}
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "SLEP",
    },
    {
        $set: { "isActive" : true}
    }
);

db.getCollection('FunctionalArea').update(
    {
        "option" : "Product",
    },
    {
        $set: { "isActive" : true}
    }
);
// Remove Functional Areas
db.getCollection('FunctionalArea').remove(
    { 'option' : 'Catalog'}
    );

	db.getCollection('FunctionalArea').remove(
    { 'option' : 'Administration'}
    );
	
db.getCollection('FunctionalArea').remove(
    { 'option' : 'Real_Estate'}
    );