import {InventorySystemRef} from './inv-system-ref.model';
import {InventoryStorageLocationRef} from './inventory-storage-location-ref.model';
import {InvPackageUnit} from './inv-package-unit.model';


export class InvReplenishView {

  public inventoryRecordId: string;
  public itemDescription: string;  // mapped to:                      InvReplenishSearchRec.itemRef.shortItemDescription
  public enterpriseProductIdentifier: string;  // mapped to:          InvReplenishSearchRec.itemRef.enterpriseProductIdentifier
  public replenishmentQuantity: number = null;  // mapped to:         NOTHING
  public level: number;  // mapped to:                                InvReplenishSearchRec.itemLocations[x].level
  public unitPrice: number;  // mapped to:                            InvReplenishSearchRec.catalogRef.price
  public inventoryMethod: string;  // mapped to:                      InvReplenishSearchRec.inventoryMethod
  public barcode: string;  // mapped to:
  public replenishmentAmount: number;  // mapped to:                  NOTHING

  public customerItemIdentifier: string;
  // PT only
  public packageUnitDescription: string;

  // send outs to BT Side
  public inventorySystemRef: InventorySystemRef;
  public locationRef: InventoryStorageLocationRef;   // locationRef.name <-- location view field
  public itemLocationIdentifier: string;
  public packaging: InvPackageUnit;  //  packaging.packageBase.sellerPackageUnit <-- packageDescription view field



  constructor(obj?: any);
  constructor(obj: InvReplenishView) {
    this.itemDescription = obj && obj.itemDescription || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.locationRef = obj && obj.locationRef || new InventoryStorageLocationRef();
    this.replenishmentQuantity = obj && obj.replenishmentQuantity || null;
    this.level = obj && obj.level || null;
    this.packaging = obj && obj.packaging || new InvPackageUnit('', 0 , '');
    this.unitPrice = obj && obj.unitPrice || null;
    this.inventoryMethod = obj && obj.inventoryMethod || '';
    this.barcode = obj && obj.barcode || '';
    this.replenishmentAmount = obj && obj.replenishmentAmount || null;
    this.inventoryRecordId = obj && obj.inventoryRecordId || null;
    this.inventorySystemRef = obj && obj.inventorySystemRef || new InventorySystemRef();
    this.itemLocationIdentifier = obj && obj.itemLocationIdentifier || '';
    this.packageUnitDescription = obj && obj.packageUnitDescription || '';
    this.customerItemIdentifier = obj && obj.customerItemIdentifier || '';
  }
}
