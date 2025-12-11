mongoexport --db receipt --collection Configuration --sort "{_id: 1}" --pretty --out receipt\Configuration.json
mongoexport --db receipt --collection DueIn --sort "{_id: 1}" --pretty --out receipt\DueIn.json
