// all guids must reference valid nodes
// for large data sets I had to increase my timeout, and split the script into 3 parts:
// update parent and ancestors, update children, then remove the guid, update field names
db = db.getSiblingDB('dmlesOrganization');
db.Node.copyTo('Organization');
db.Organization.find().forEach(function (nodeDoc) {
    const guidParent = db.Node.findOne({guid: nodeDoc.parent});
    if (guidParent) {
        nodeDoc.parent = guidParent._id.valueOf();
    } else {
        print('cant find the matching parent node for guid: ' + guidParent);
    }

    if (nodeDoc.ancestry != null) {
        const idAncestors = [];
        const ancestors = nodeDoc.ancestry.split(',');
        ancestors.forEach(function (ancestorGuid) {
            if (ancestorGuid.length > 1) {
                const anc = db.Node.findOne({ guid: ancestorGuid });
                if (anc) {
                    idAncestors.push(anc._id.valueOf());
                }
            }
        });
        let newAncestors = '';
        idAncestors.forEach(function (idValue) {
            newAncestors += idValue += ',';

        });
        nodeDoc.ancestry = newAncestors;
        db.Organization.save(nodeDoc);

    }


});

