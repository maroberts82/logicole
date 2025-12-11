import {InvStratificationRef} from './inv-stratification-ref.model';

export class InvItemStorage {
  public itemStorageIdentifier: string;
  public stratificationRef: InvStratificationRef;
  public onHandQty: number;
  public inPickQty: number;
  public inPutQty: number;
  public lotNumber: string;
  public discrepancyQty: number;
  public expirationDate: Date;
  public revisedExpirationDate: Date;
  public createdBy: string;
  public createdDate: string;
  public updatedBy: string;
  public updatedDate: string;
  public countInProgress: boolean;
  public lastAuditDate: Date;
  public manufacturerDate: Date;
  public incompleteFlag: boolean;
  public manufacturerName: string;
  public authorityForExtension: string;
  public emergencyUseAuthorization: string;
  public maintenanceActivity: string;
  public equipmentControlNumber: string;
  public modelNumber: string;
  public serialNumber: string;
  public acquisitionDate: Date;

  // PT Only
  public selected: boolean;
  public transferQuantity: number;
  public csvManufacturerDate: string;
  public csvExpirationDate: string;
  public csvRevisedExpirationDate: string;
  public csvAcquisitionDate: string;



  constructor(obj?: any);
  constructor(obj: InvItemStorage) {
    this.itemStorageIdentifier = obj && obj.itemStorageIdentifier || null;
    if (obj && obj.stratificationRef) {
      this.stratificationRef = new InvStratificationRef(obj.stratificationRef);
    } else {
      this.stratificationRef = new InvStratificationRef();
    }
    this.incompleteFlag = obj && obj.incompleteFlag || false;
    this.manufacturerName = obj && obj.manufacturerName || '';
    this.authorityForExtension = obj && obj.authorityForExtension || '';
    this.emergencyUseAuthorization = obj && obj.emergencyUseAuthorization || '';
    this.maintenanceActivity = obj && obj.maintenanceActivity || '';
    this.equipmentControlNumber = obj && obj.equipmentControlNumber || '';
    this.modelNumber = obj && obj.modelNumber || '';
    this.serialNumber = obj && obj.serialNumber || '';
    this.onHandQty = obj && obj.onHandQty || 0;
    this.inPickQty = obj && obj.inPickQty || 0;
    this.inPutQty = obj && obj.inPutQty || 0;
    this.lotNumber = obj && obj.lotNumber || null;
    this.discrepancyQty = obj && obj.discrepancyQty || 0;
    if (obj && obj.acquisitionDate) {
      this.acquisitionDate = new Date(obj.acquisitionDate);
    } else {
      this.acquisitionDate = null;
    }
    if (obj && obj.expirationDate) {
      this.expirationDate = new Date(obj.expirationDate);
    } else {
      this.expirationDate = null;
    }
    if (obj && obj.revisedExpirationDate) {
      this.revisedExpirationDate = new Date(obj.revisedExpirationDate);
    } else {
      this.revisedExpirationDate = null;
    }
    this.createdBy = obj && obj.createdBy || null;
    this.createdDate = obj && obj.createdDate || null;
    this.updatedBy = obj && obj.updatedBy || null;
    this.updatedDate = obj && obj.updatedDate || null;
    this.countInProgress = obj && obj.countInProgress || false;
    if (obj && obj.lastAuditDate) {
      this.lastAuditDate = new Date(obj.lastAuditDate);
    } else {
      this.lastAuditDate = null;
    }
    if (obj && obj.manufacturerDate) {
      this.manufacturerDate = new Date(obj.manufacturerDate);
    } else {
      this.manufacturerDate = null;
    }
  }
}
