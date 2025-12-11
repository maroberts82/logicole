mongoimport --db spaceManagement --collection AttributeType --file spaceManagement\AttributeType.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection CleaningRequirement --file spaceManagement\CleaningRequirement.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection HazardType --file spaceManagement\HazardType.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection SpaceType --file spaceManagement\SpaceType.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection Space --file spaceManagement\Space.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection Occupant --file spaceManagement\Occupant.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection Configuration --file spaceManagement\Configuration.json --host localhost --port 27017 --drop

mongoimport --db spaceManagement --collection Floor --file spaceManagement\Floor.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection FloorPlanLayer --file spaceManagement\FloorPlanLayer.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection Zone --file spaceManagement\Zone.json --host localhost --port 27017 --drop
mongoimport --db spaceManagement --collection ZoneType --file spaceManagement\ZoneType.json --host localhost --port 27017 --drop

call SpaceCreateIndexes.cmd
