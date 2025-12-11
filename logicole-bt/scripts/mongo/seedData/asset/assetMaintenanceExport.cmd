echo off

mongoexport --db asset --collection AuthoritativeProcedure --sort "{_id: 1}" --pretty --out asset\AuthoritativeProcedure.json
mongoexport --db asset --collection BusinessContact --sort "{_id: 1}" --pretty --out asset\BusinessContact.json
mongoexport --db asset --collection ItemRecipient --sort "{name: 1}" --pretty --out asset\ItemRecipient.json
mongoexport --db asset --collection MaintenanceProcedure --sort "{_id: 1}" --pretty --out asset\MaintenanceProcedure.json
mongoexport --db asset --collection RegulatoryComplianceAction --sort "{name: 1}" --pretty --out asset\RegulatoryComplianceAction.json
mongoexport --db asset --collection RegulatoryComplianceCode --sort "{name: 1}" --pretty --out asset\RegulatoryComplianceCode.json
mongoexport --db asset --collection RegulatoryComplianceSubject --sort "{name: 1}" --pretty --out asset\RegulatoryComplianceSubject.json
mongoexport --db asset --collection Schedule --sort "{_id: 1}" --pretty --out asset\Schedule.json
mongoexport --db asset --collection Skill --sort "{_id: 1}" --pretty --out asset\Skill.json
