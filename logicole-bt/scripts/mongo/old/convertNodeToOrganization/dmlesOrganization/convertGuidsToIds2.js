db = db.getSiblingDB('dmlesOrganization');
db.Organization.find().forEach(function (nodeDoc) {
    if (nodeDoc.children != null) {
        const idChildren = [];
        nodeDoc.children.forEach(function (child) {
            if (child != null) {
                const guidChild = db.Node.findOne({guid: child});
                if (guidChild == null) {
                    print('cant find the matching child node for guid: ' + child);
                } else {
                    const id = guidChild._id.valueOf();
                    if (idChildren.includes(id) === false) {
                        idChildren.push(id);
                    }
                }
            }
        })
        delete(nodeDoc.children);
        nodeDoc.children = idChildren;
        db.Organization.save(nodeDoc);
    }

});
