mongoexport --db realPropertySection --collection Section --sort "{_id: 1}" --out realPropertySection\Section.json
mongoexport --db realPropertySection --collection ComponentSubtype --sort "{_id: 1}" --out realPropertySection\ComponentSubtype.json
mongoexport --db realPropertySection --collection PaintType --sort "{_id: 1}" --out realPropertySection\PaintType.json
mongoexport --db realPropertySection --collection Configuration --sort "{_id: 1}" --out realPropertySection\Configuration.json
mongoexport --db realPropertySection --collection ComponentSubtypeHierarchy --sort "{_id: 1}" --out realPropertySection\ComponentSubtypeHierarchy.json
mongoexport --db realPropertySection --collection ComponentSubtypeUnit --sort "{_id: 1}" --out realPropertySection\ComponentSubtypeUnit.json
