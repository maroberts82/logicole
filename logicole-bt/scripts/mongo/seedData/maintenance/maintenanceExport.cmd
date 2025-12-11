echo off

mongoexport --db maintenance --collection Configuration    --sort "{property: 1}" --pretty --out maintenance\Configuration.json
mongoexport --db maintenance --collection JobClass         --sort "{code: 1}"     --pretty --out maintenance\JobClass.json
mongoexport --db maintenance --collection SpecialCharacter --sort "{_id: 1}"      --pretty --out maintenance\SpecialCharacter.json
