mongoimport --db realPropertySection --collection Section --file realPropertySection\Section.json --host localhost --port 27017 --drop
mongoimport --db realPropertySection --collection ComponentSubtype --file realPropertySection\ComponentSubtype.json --host localhost --port 27017 --drop
mongoimport --db realPropertySection --collection PaintType --file realPropertySection\PaintType.json --host localhost --port 27017 --drop
mongoimport --db realPropertySection --collection Configuration --file realPropertySection\Configuration.json --host localhost --port 27017 --drop
mongoimport --db realPropertySection --collection ComponentSubtypeHierarchy --file realPropertySection\ComponentSubtypeHierarchy.json --host localhost --port 27017 --drop
mongoimport --db realPropertySection --collection ComponentSubtypeUnit --file realPropertySection\ComponentSubtypeUnit.json --host localhost --port 27017 --drop