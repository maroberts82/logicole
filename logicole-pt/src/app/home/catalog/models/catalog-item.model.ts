import {Item} from './item.model';
import {ItemSummary} from '../item-management/models/item-summary.model';
import {AssemblageRef} from '../../assemblage/models/assemblage-ref.model';
import {EnterpriseSourcingRef} from './enterprise-sourcing-ref.model';
import {Catalog} from './catalog.model';

export class CatalogItem extends Catalog {
  public item: Item;
  public itemSummary: ItemSummary;

  constructor(obj?: any) {
    super(obj);
    this.item = obj && obj.item || new Item();
    this.itemSummary = obj && obj.itemSummary || new ItemSummary();
  }
}
