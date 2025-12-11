echo off

mongoexport --db dmlesOrganization --collection Node --sort "{_id: 1}" --query "{ 'nodeTypeRef.name' : 'Site', 'ancestry' : {$not : /620a73a7c21b8d525b85a96b/} }" --fields "_id,dmlssKey,milServiceId,name,nodeIdentifier,parentId" --type=csv --out dmlesOrganization\NonVaSites.csv

