mongoexport --db spaceManagement --collection AttributeType --sort "{_id: 1}" --out spaceManagement\AttributeType.json
mongoexport --db spaceManagement --collection CleaningRequirement --sort "{_id: 1}" --out spaceManagement\CleaningRequirement.json
mongoexport --db spaceManagement --collection HazardType --sort "{_id: 1}" --out spaceManagement\HazardType.json

mongoexport --db spaceManagement --collection SpaceType --sort "{_id: 1}" --out spaceManagement\SpaceType.json
mongoexport --db spaceManagement --collection Space --sort "{_id: 1}" --out spaceManagement\Space.json

mongoexport --db spaceManagement --collection Occupant --sort "{_id: 1}" --out spaceManagement\Occupant.json
mongoexport --db spaceManagement --collection Configuration --sort "{_id: 1}" --out spaceManagement\Configuration.json

mongoexport --db spaceManagement --collection Floor --sort "{_id: 1}" --out spaceManagement\Floor.json
mongoexport --db spaceManagement --collection FloorPlanLayer --sort "{_id: 1}" --out spaceManagement\FloorPlanLayer.json
mongoexport --db spaceManagement --collection Zone --sort "{_id: 1}" --out spaceManagement\Zone.json
mongoexport --db spaceManagement --collection ZoneType --sort "{_id: 1}" --out spaceManagement\ZoneType.json
