import {InventorySystemRef} from './inv-system-ref.model';
import {InvItemLocation} from './inv-item-location.model';
import {SellerRef} from '../../fulfillment/models/seller-ref.model';
import {InvPlanning} from './inv-planning.model';
import {ItemRef} from '../../catalog/models/item-ref.model';
import {InvPackageUnit} from './inv-package-unit.model';
import {InventoryRecordStatus} from './inventory-record-status.model';
import {ItemQuantity} from './item.quantity.model';
import {CatalogRef} from '../../catalog/models/catalog-ref.model';
import {AssemblageRef} from '../../assemblage/models/assemblage-ref.model';
import {Attachment, Note} from '@lc-app-models';
import {AssemblageItemRef} from '../../assemblage/models/assemblage-item-ref.model';

export class InvRecord {
  public id: string;
  public inventorySystemRef: InventorySystemRef;
  public allowSplitPack: boolean;
  public itemRef: ItemRef;
  public catalogRef: CatalogRef;
  public unitOfInventory: InvPackageUnit;
  public sellerRef: SellerRef;
  public recordStatus: InventoryRecordStatus;
  public maximumReleaseQty: number; // TODO remove?
  public queuedForPickQty: number;
  public queuedForPutQty: number;
  public itemLocations: InvItemLocation[];
  public recordTotalOnHandBalance: ItemQuantity;
  public dueInQuantity: number;
  public dueOutQuantity: number;
  public movingAverageCost: number;
  public inventoryPlanning: InvPlanning;
  public notes: Note[];
  public attachments: Attachment[];
  public assemblageRef: AssemblageRef;
  public assemblageItemRef: AssemblageItemRef;

  // PT only
  public selected: boolean = false;

  constructor(obj?: any);
  constructor(obj: InvRecord) {
    this.id = obj && obj.id || null;
    this.inventorySystemRef = obj && obj.inventorySystemRef || new InventorySystemRef();
    this.allowSplitPack = obj && obj.allowSplitPack || false;
    this.itemRef = obj && obj.itemRef || new ItemRef();
    this.catalogRef = obj && obj.catalogRef || new CatalogRef();
    this.assemblageRef = obj && obj.assemblageRef || new AssemblageRef();
    this.assemblageItemRef = obj && obj.assemblageItemRef || new AssemblageItemRef();
    this.unitOfInventory = obj && obj.unitOfInventory || new InvPackageUnit('', 0, '');
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    this.maximumReleaseQty = obj && obj.maximumReleaseQty || 0;

    this.queuedForPickQty = obj && obj.queuedForPickQty || 0;
    this.queuedForPutQty = obj && obj.queuedForPutQty || 0;
    this.recordTotalOnHandBalance = obj && obj.recordTotalOnHandBalance ? new ItemQuantity(obj.recordTotalOnHandBalance) : new ItemQuantity();
    this.dueInQuantity = obj && obj.dueInQuantity || 0;
    this.dueOutQuantity = obj && obj.dueOutQuantity || 0;
    this.itemLocations = obj && obj.itemLocations || [];
    this.inventoryPlanning = obj && obj.inventoryPlanning || new InvPlanning();
    this.notes = obj && obj.notes || [];
    this.attachments = obj && obj.attachments || [];
    this.movingAverageCost = obj && obj.movingAverageCost || 0;
    this.selected = obj && obj.selected || false;
  }
}

