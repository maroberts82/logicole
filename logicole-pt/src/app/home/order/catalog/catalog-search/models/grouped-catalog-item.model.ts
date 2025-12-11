import {Item} from '../../../../catalog/models/item.model';
import {CatalogPurchase} from '../../../models/catalog-purchase.model';

export class GroupedCatalogItem {
  public key: Item;
  public selectedCatalogRecord: CatalogPurchase;
  public value: CatalogPurchase[];

  constructor(obj?: GroupedCatalogItem) {
    this.key = obj && obj.key;
    this.selectedCatalogRecord = obj && obj.selectedCatalogRecord || new CatalogPurchase();
    this.value = obj && obj.value || [];
  }
}
