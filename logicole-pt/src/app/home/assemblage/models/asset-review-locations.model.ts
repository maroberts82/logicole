import {InvStratificationRef} from '../../inventory/models/inv-stratification-ref.model';

export class AssetReviewLocationsModel {
  public inventoryRecordId: string = '';
  public itemLocationIdentifier: string = '';
  public assemblage: string = '';
  public customerItemIdentifier: string = '';
  public enterpriseProductIdentifier: string = '';
  public itemDescription: string = '';
  public location: string = '';
  public lotNumber: string = '';
  public manufacturerName: string = '';
  public manufacturerDate: Date;
  public expiredDate: Date;
  public revisedExpiredDate: Date;
  public allowQuantity: number;
  public onHandQuantity: number;
  public transferQuantity: number;
  public stratificationRef: InvStratificationRef;
  public authorityForExtension: string = '';
  public emergencyUseAuthorization: string = '';

  constructor(obj?: any) {
    this.inventoryRecordId = obj && obj.inventoryRecordId || '';
    this.itemLocationIdentifier = obj && obj.itemLocationIdentifier || '';
    this.assemblage = obj && obj.assemblage || '';
    this.customerItemIdentifier = obj && obj.customerItemIdentifier || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.location = obj && obj.location || '';
    this.lotNumber = obj && obj.lotNumber || '';
    this.manufacturerName = obj && obj.manufacturerName || '';
    this.manufacturerDate = obj && obj.manufacturerDate || null;
    this.expiredDate = obj && obj.expiredDate || null;
    this.allowQuantity = obj && obj.allowQuantity || 0;
    this.onHandQuantity = obj && obj.onHandQuantity || 0;
    this.transferQuantity = obj && obj.transferQuantity || 0;
    this.stratificationRef = new InvStratificationRef();
  }
}
