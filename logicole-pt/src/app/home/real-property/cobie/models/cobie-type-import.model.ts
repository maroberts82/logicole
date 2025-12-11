import {COBieImportBase} from './cobie-import-base.model';

export class COBieTypeImport extends COBieImportBase {
  public id: string = '';
  public rpieIndexNumber: string = '';
  public cobieCategoryNumber: string = '';
  public rpieDescription: string = '';
  public assetTypeCode: string = '';
  public manufacturerName: string = '';
  public modelNumber: string = '';
  public partsWarrantyVendorName: string = '';
  public partsWarrantyDuration: number = null;
  public laborWarrantyVendorName: string = '';
  public laborWarrantyDuration: number = null;
  public warrantyDurationUnit: string = '';
  public rpieReplacementCost: number = null;
  public rpieLifeExpectancy: number = null;
  public durationUnitCode: string = '';
  public warrantyDescription: string = '';

  constructor(obj?: COBieTypeImport) {
    super(obj);
    this.id = obj && obj.id || '';
    this.rpieIndexNumber = obj && obj.rpieIndexNumber || '';
    this.cobieCategoryNumber = obj && obj.cobieCategoryNumber || '';
    this.rpieDescription = obj && obj.rpieDescription || '';
    this.assetTypeCode = obj && obj.assetTypeCode || '';
    this.manufacturerName = obj && obj.manufacturerName || '';
    this.modelNumber = obj && obj.modelNumber || '';
    this.partsWarrantyVendorName = obj && obj.partsWarrantyVendorName || '';
    this.partsWarrantyDuration = obj && obj.partsWarrantyDuration || null;
    this.laborWarrantyVendorName = obj && obj.laborWarrantyVendorName || '';
    this.laborWarrantyDuration = obj && obj.laborWarrantyDuration || null;
    this.warrantyDurationUnit = obj && obj.warrantyDurationUnit || '';
    this.rpieReplacementCost = obj && obj.rpieReplacementCost || null;
    this.rpieLifeExpectancy = obj && obj.rpieLifeExpectancy || null;
    this.durationUnitCode = obj && obj.durationUnitCode || '';
    this.warrantyDescription = obj && obj.warrantyDescription || '';
  }
}
