import {InventorySystemRef} from './inv-system-ref.model';
import {InvPotentialExcessItemLocation} from './inv-potential-excess-item-location.model';

export class InvPotentialExcess {
  public inventoryRecordId: string;
  public inventoryOwnerRef: InventorySystemRef;
  public itemId: string;
  public itemDescription: string;
  public enterpriseProductIdentifier: string;
  public unitOfInventoryPrice: number;
  public unitOfInventoryQty: number;
  public unitOfInventory: string;
  public isHazardousMaterial: boolean;
  public itemLocations: InvPotentialExcessItemLocation[];
  public potentialExcessQty: number;
  public reportedExcessQty: number;
  public adjustmentToReportedExcessQty: number;

  constructor(obj?: InvPotentialExcess) {
    this.inventoryRecordId = obj && obj.inventoryRecordId || '';
    if (obj && obj.inventoryOwnerRef) {
      this.inventoryOwnerRef = new InventorySystemRef(obj.inventoryOwnerRef);
    } else {
      this.inventoryOwnerRef = new InventorySystemRef();
    }
    this.itemId = obj && obj.itemId || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.unitOfInventoryPrice = obj && obj.unitOfInventoryPrice || 0;
    this.unitOfInventoryQty = obj && obj.unitOfInventoryQty || 0;
    this.unitOfInventory = obj && obj.unitOfInventory || '';
    this.isHazardousMaterial = obj && obj.isHazardousMaterial || false;
    if (obj && obj.itemLocations) {
      this.itemLocations = [];
      for (let i = 0; i < obj.itemLocations.length; i++) {
        this.itemLocations.push(new InvPotentialExcessItemLocation(obj.itemLocations[i]));
      }
    } else {
      this.itemLocations = [];
    }
    this.potentialExcessQty = obj && obj.potentialExcessQty || 0;
    this.reportedExcessQty = obj && obj.reportedExcessQty || 0;
    this.adjustmentToReportedExcessQty = obj && obj.adjustmentToReportedExcessQty || 0;
  }
}
