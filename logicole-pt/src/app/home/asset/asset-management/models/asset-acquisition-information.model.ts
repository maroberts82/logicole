import {AssetWarranty} from './asset-warranty.model';

export class AssetAcquisitionInformation {
  public acquisitionCost: number = null;
  public acquisitionDate: Date = new Date();
  public accumulatedDepreciation: number = null;
  public contractPoc: string = '';
  public purchaseOrderNumber: string = '';
  public replacementCost: number = null;
  public vendorContactId: string = '';
  public warranty: AssetWarranty = new AssetWarranty();
}
