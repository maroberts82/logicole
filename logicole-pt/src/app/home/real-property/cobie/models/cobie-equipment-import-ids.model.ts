export class COBieEquipmentImportIds {
    public cobieComponentImportId: string;
    public cobieTypeImportId: string;

    // PT ONLY
    public selected: boolean = false;

    constructor(obj?: COBieEquipmentImportIds) {
        this.cobieComponentImportId = obj && obj.cobieComponentImportId || null;
        this.cobieTypeImportId = obj && obj.cobieTypeImportId || null;
        this.selected = obj && obj.selected || false;
    }
}
