db = db.getSiblingDB('dmlesOrganization');

db.Organization.update({},{ $unset: { guid:1}},{multi: true});
db.Organization.updateMany( {}, { $rename: { 'nodeTypeRef': 'organizationTypeRef' } } );
db.Organization.updateMany( {}, { $rename: { 'parent': 'parentId' } } );
db.Organization.updateMany( {}, { $rename: { 'children': 'childIds' } } );

// TODO add drop
// db.Node.drop();