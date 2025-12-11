import {InventorySystemRef} from '../../../inventory/models/inv-system-ref.model';
import {CatalogRef} from '../../../catalog/models/catalog-ref.model';
import {PriorityCodeRef} from './priority-code-ref.model';
import {SellerRef} from '../../../fulfillment/models/seller-ref.model';
import {ReplenishmentLocation} from './replenishment-location';
import {DueOutRef} from "../../../receiving/models/dueOut-ref.model";

export class ReplenishmentRecord {
  public inventoryRecordId: string;
  public inventorySystemRef: InventorySystemRef;
  public enterpriseProductIdentifier: string;
  public itemId: '';
  public itemDescription: string;
  public catalogRef: CatalogRef;
  public replenishmentLocation: ReplenishmentLocation;
  public sellerRef: SellerRef;
  public priorityCodeRef: PriorityCodeRef;
  public dueOutRefs: Array<DueOutRef>;

  constructor(obj?: ReplenishmentRecord) {
    this.inventoryRecordId = obj && obj.inventoryRecordId || '';
    this.inventorySystemRef = obj && obj.inventorySystemRef || null;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.itemId = obj && obj.itemId || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.catalogRef = obj && obj.catalogRef || null;
    this.replenishmentLocation = obj && obj.replenishmentLocation || null;
    this.sellerRef = obj && obj.sellerRef || null;
    this.priorityCodeRef = obj && obj.priorityCodeRef || null;
    this.dueOutRefs = obj && obj.dueOutRefs || [];
  }
}
