import { COBieImportBase } from './cobie-import-base.model';

export class COBieComponentImport extends COBieImportBase {
    public id: string = '';
    public rpieIndexNumber: string = '';
    public cobieComponentTypeName: string = '';
    public localRoomNumber: string = '';
    public componentDescription: string = '';
    public manufacturerSerialNumber: string = '';
    public installationDate: Date = null;
    public warrantyStartDate: Date = null;
    public catalogNumber: string = '';
    public barCodeNumber: string = '';
    public purchaseOrderNumber: string = '';
    public acquisitionCost: number = null;
    public fmSystemName: string = '';

    public facilitySystemCode: string = '';
    public facilitySystemDescription: string = '';
    public facilitySubsystemCode: string = '';
    public facilitySubsystemDescription: string = '';
    public assemblyCategoryCode: string = '';
    public assemblyCategoryDescription: string = '';
    public nomenclatureCode: string = '';
    public nomenclatureText: string = '';

    // NOTE: The following 4 fields are not part of the corresponding BT Business Object
    public facilitySystem: string;
    public facilitySubsystem: string;
    public assemblyCategory: string;
    public nomenclature: string;

    constructor(obj?: COBieComponentImport) {
        super(obj);
        this.id = obj && obj.id || '';
        this.rpieIndexNumber = obj && obj.rpieIndexNumber || '';
        this.cobieComponentTypeName = obj && obj.cobieComponentTypeName || '';
        this.localRoomNumber = obj && obj.localRoomNumber || '';
        this.componentDescription = obj && obj.componentDescription || '';
        this.manufacturerSerialNumber = obj && obj.manufacturerSerialNumber || '';
        this.installationDate = obj && obj.installationDate || null;
        this.warrantyStartDate = obj && obj.warrantyStartDate || null;
        this.catalogNumber = obj && obj.catalogNumber || '';
        this.barCodeNumber = obj && obj.barCodeNumber || '';
        this.purchaseOrderNumber = obj && obj.purchaseOrderNumber || '';
        this.acquisitionCost = obj && obj.acquisitionCost || null;
        this.fmSystemName = obj && obj.fmSystemName || '';
        this.facilitySystemCode = obj && obj.facilitySystemCode || '';
        this.facilitySystemDescription = obj && obj.facilitySystemDescription || '';
        this.facilitySubsystemCode = obj && obj.facilitySubsystemCode || '';
        this.facilitySubsystemDescription = obj && obj.facilitySubsystemDescription || '';
        this.assemblyCategoryCode = obj && obj.assemblyCategoryCode || '';
        this.assemblyCategoryDescription = obj && obj.assemblyCategoryDescription || '';
        this.nomenclatureCode = obj && obj.nomenclatureCode || '';
        this.nomenclatureText = obj && obj.nomenclatureText || '';

        this.facilitySystem = obj && obj.facilitySystem || '';
        this.facilitySubsystem = obj && obj.facilitySubsystem || '';
        this.assemblyCategory = obj && obj.assemblyCategory || '';
        this.nomenclature = obj && obj.nomenclature || '';

    }
}
