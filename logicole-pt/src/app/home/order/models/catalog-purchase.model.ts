import {AssemblageRef} from '../../assemblage/models/assemblage-ref.model';
import {Catalog} from '../../catalog/models/catalog.model';
import {Item} from '../../catalog/models/item.model';
import {AssemblageItem} from '../../assemblage/models/assemblage-item.model';
import {InvRecord} from '../../inventory/models/inv-record.model';

export class CatalogPurchase  {
  public catalog: Catalog;
  public item: Item;
  public orderQuantity: number = 1;
  public text: string;

  public oneTimeBuy: boolean;
  public assemblageRef: AssemblageRef;
  public createdDate: Date;  // from Metadata?
  public assemblageItems: AssemblageItem[] = [];
  public inventoryRecords: InvRecord[] = [];
  public assemblageItemId: string;

  constructor(obj?: CatalogPurchase) {
    this.catalog = obj && obj.catalog || new Catalog();
    this.item = obj && obj.item || new Item();
    this.orderQuantity = obj && obj.orderQuantity || 1;
    this.text = obj && obj.text || '';

    this.oneTimeBuy = obj && obj.oneTimeBuy || false;
    this.assemblageRef = obj && obj.assemblageRef || new AssemblageRef();
    this.createdDate = obj && obj.createdDate || null;
    this.assemblageItems = obj && obj.assemblageItems || [];
    this.inventoryRecords = obj && obj.inventoryRecords || [];
    this.assemblageItemId = obj && obj.assemblageItemId || '';
  }
}
